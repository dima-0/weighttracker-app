package me.dima.weighttracker.viewmodel.model.filter

import me.dima.weighttracker.data.model.DailyEntry
import java.time.LocalDate

class ToDateFilter(val to: LocalDate): IFilter {
    override fun apply(entry: DailyEntry): Boolean {
        return entry.date <= to
    }

    override fun id(): String {
        return "ToDateFilter"
    }
}