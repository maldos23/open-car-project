package org.opencarproject.launcher.core.pure

import org.opencarproject.launcher.core.model.CatalogItem
import org.opencarproject.launcher.core.model.CatalogItemKind

/** Finds shortcuts whose app is gone (uninstalled, disabled or its activity renamed). */
object MissingApps {

    /**
     * The [shortcuts] ("package/activity") that are not in the [catalog]. Until the catalog has
     * listed the apps nothing counts as missing, so valid shortcuts never flash as broken.
     */
    fun of(shortcuts: Collection<String>, catalog: List<CatalogItem>): Set<String> {
        val installed = catalog.filter { it.kind == CatalogItemKind.APP }.mapTo(mutableSetOf()) { it.key }
        return if (installed.isEmpty()) emptySet() else shortcuts.filterNotTo(mutableSetOf()) { it in installed }
    }
}
