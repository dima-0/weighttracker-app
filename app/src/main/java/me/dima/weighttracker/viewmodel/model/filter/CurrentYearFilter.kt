package me.dima.weighttracker.viewmodel.model.filter

import me.dima.weighttracker.data.model.DailyEntry
import java.time.LocalDate

class CurrentYearFilter: IFilter {
    private val currentYear: Int = LocalDate.now().year

    override fun apply(entry: DailyEntry): Boolean {
        return entry.date.year == currentYear;
    }

    override fun id(): String {
        return "CurrentYearFilter"
    }
}