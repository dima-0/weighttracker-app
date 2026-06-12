package me.dima.weighttracker.viewmodel.model.filter

import me.dima.weighttracker.data.model.DailyEntry
import java.time.LocalDate

class FromDateFilter(val from: LocalDate): IFilter {
    override fun apply(entry: DailyEntry): Boolean {
        return entry.date >= from
    }

    override fun id(): String {
        return "FromDateFilter"
    }
}