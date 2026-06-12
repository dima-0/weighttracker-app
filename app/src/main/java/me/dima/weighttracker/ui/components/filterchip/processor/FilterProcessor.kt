package me.dima.weighttracker.ui.components.filterchip.processor

import androidx.compose.runtime.snapshots.SnapshotStateList
import me.dima.weighttracker.viewmodel.model.filter.IFilter
import kotlin.reflect.KClass

class FilterProcessor(
    val filters: SnapshotStateList<IFilter>
) {
    fun selectFilter(filter: IFilter) {
        deselectFilter(filter::class)
        filters.add(filter)
    }

    fun <T: IFilter> deselectFilter(filterClass: KClass<T>) {
        filters.removeIf { filterClass.isInstance(it)  }
    }
}