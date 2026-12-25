package org.opencarproject.launcher.domain.usecase

import org.opencarproject.launcher.core.model.LayoutDefinition
import org.opencarproject.launcher.core.model.PlacedItem
import org.opencarproject.launcher.core.pure.GridMath
import org.opencarproject.launcher.domain.repository.LayoutRepository

/**
 * Puts back an item taken off by [RemoveItem]: where it was or, if something is there now, in the
 * nearest free slot. `null` if the grid is full.
 */
class RestoreItem(private val layoutRepository: LayoutRepository) {
    suspend operator fun invoke(current: LayoutDefinition, item: PlacedItem): LayoutDefinition? {
        // Added again by hand in the meantime: nothing to do.
        if (current.items.any { it.id == item.id }) return current
        val placed = GridMath.fit(item, current.items, current.grid) ?: return null
        val updated = current.copy(items = current.items + placed, removedWidgetIds = current.removedWidgetIds - item.widgetId)
        layoutRepository.saveLayout(updated)
        return updated
    }
}
