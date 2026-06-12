package me.dima.weighttracker.viewmodel.model

data class HistoryWeekEntry(
    val historyDayEntries: List<HistoryDayEntry>,
    val avgWeight: Double,
    val avgKcal: Int,
    val diffWeight: Double,
    val diffWeightPercentage: Double,
    val diffKcal: Int,
    val diffKcalPercentage: Double
)