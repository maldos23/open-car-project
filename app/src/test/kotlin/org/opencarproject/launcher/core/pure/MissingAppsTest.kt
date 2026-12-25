package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Test
import org.opencarproject.launcher.core.model.CatalogItem
import org.opencarproject.launcher.core.model.CatalogItemKind

class MissingAppsTest {
    private val maps = CatalogItem(CatalogItemKind.APP, "maps/Main", "Maps", "maps")
    private val widget = CatalogItem(CatalogItemKind.WIDGET, "gone/Main", "Widget", "gone")

    @Test
    fun onlyShortcutsWithoutAnApp_areMissing() {
        assertEquals(setOf("gone/Main"), MissingApps.of(listOf("maps/Main", "gone/Main"), listOf(maps, widget)))
    }

    @Test
    fun untilAppsAreListed_nothingIsMissing() {
        assertEquals(emptySet<String>(), MissingApps.of(listOf("maps/Main"), emptyList()))
        assertEquals(emptySet<String>(), MissingApps.of(listOf("maps/Main"), listOf(widget)))
    }
}
