package me.dima.weighttracker.viewmodel.model

import me.dima.weighttracker.data.model.DailyEntry

data class HistoryDayEntry(
    val dailyEntry: DailyEntry,
    val diffWeight: Double,
    val diffWeightPercentage: Double,
    val diffKcal: Int,
    val diffKcalPercentage: Double
)