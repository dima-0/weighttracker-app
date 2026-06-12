package me.dima.weighttracker.viewmodel.usecase

import me.dima.weighttracker.data.model.DailyEntry
import me.dima.weighttracker.viewmodel.model.filter.IFilter

class FilterUseCase {
    operator fun invoke(entries: List<DailyEntry>, filterList: List<IFilter>): List<DailyEntry> {
        return entries.filter {entry -> filterList.map { filter -> filter.apply(entry) }.all { it } }
    }
}