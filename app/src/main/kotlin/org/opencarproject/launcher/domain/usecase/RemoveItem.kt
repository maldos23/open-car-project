package org.opencarproject.launcher.domain.usecase

import org.opencarproject.launcher.core.model.CatalogItemKind
import org.opencarproject.launcher.core.model.LayoutDefinition
import org.opencarproject.launcher.domain.repository.LayoutRepository

/**
 * Removes an item from the home screen. A native widget keeps its `appWidgetId` (and with it its
 * configuration), so [RestoreItem] can put it back, until [ReleaseRemovedWidgets] frees it.
 */
class RemoveItem(private val layoutRepository: LayoutRepository) {
    suspend operator fun invoke(current: LayoutDefinition, itemId: String): LayoutDefinition {
        val item = current.items.find { it.id == itemId } ?: return current
        val hasWidget = item.kind == CatalogItemKind.WIDGET && item.widgetId >= 0
        val updated = current.copy(
            items = current.items - item,
            removedWidgetIds = if (hasWidget) current.removedWidgetIds + item.widgetId else current.removedWidgetIds,
        )
        layoutRepository.saveLayout(updated)
        return updated
    }
}
