package org.opencarproject.launcher.domain.usecase

import org.opencarproject.launcher.core.model.LayoutDefinition
import org.opencarproject.launcher.domain.repository.LayoutRepository
import org.opencarproject.launcher.domain.repository.WidgetHostGateway

/** Frees the native widgets taken off by [RemoveItem] that will not be put back. */
class ReleaseRemovedWidgets(
    private val host: WidgetHostGateway,
    private val layoutRepository: LayoutRepository,
) {
    /** Frees [ids], all of them by default; the others can still be put back. */
    suspend operator fun invoke(current: LayoutDefinition, ids: List<Int> = current.removedWidgetIds): LayoutDefinition {
        if (ids.isEmpty()) return current
        // Never one that is on the home screen, whatever the saved list says.
        val placed = current.items.map { it.widgetId }
        // This runs at startup: a system error here must not keep the home screen from loading.
        (ids - placed.toSet()).forEach { runCatching { host.deleteWidget(it) } }
        // Saved last: if the process dies in between, freeing them again does no harm.
        val updated = current.copy(removedWidgetIds = current.removedWidgetIds - ids.toSet())
        layoutRepository.saveLayout(updated)
        return updated
    }
}
