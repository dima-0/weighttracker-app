package me.dima.weighttracker.viewmodel.model.filter

import me.dima.weighttracker.data.model.DailyEntry

interface IFilter {
    fun apply(entry: DailyEntry): Boolean
    fun id(): String {
        return "Filter"
    }
}