package me.dima.weighttracker.ui.components.history

import me.dima.weighttracker.data.model.DailyEntry


class WeekViewCalculator(
    val currentWeekEntries: List<DailyEntry>,
    val previousWeekEntries: List<DailyEntry>? = null,
) {
    private val avgWeightPreviousWeek: Double? = calcAvgWeight(previousWeekEntries)
    private val avgKcalPreviousWeek: Int? = calcAvgKcal(previousWeekEntries)

    val avgWeight: Double = calcAvgWeight(currentWeekEntries)!!
    val avgWeightDiff: Double? = diffToPreviousWeekWeight()
    val avgWeightDiffPercent: Double? = diffPercentToPreviousWeekWeight()
    val avgKcal: Int = calcAvgKcal(currentWeekEntries)!!
    val avgKcalDiff: Int? = diffToPreviousWeekKcal()
    val avgKcalDiffPercent: Double? = diffPercentToPreviousWeekKcal()

    private fun getPreviousEntry(index: Int): DailyEntry? {
        val previousEntryIndex: Int = index + 1
        return if (previousEntryIndex < currentWeekEntries.size) currentWeekEntries[previousEntryIndex] else if (!previousWeekEntries.isNullOrEmpty()) previousWeekEntries.first() else null
    }

    private fun calcAvgWeight(list: List<DailyEntry>?): Double? {
        if (list == null) return null
        return list
            .mapNotNull { it.weightKg }
            .average()
    }

    private fun calcAvgKcal(list: List<DailyEntry>?): Int? {
        if (list == null) return null
        return list
            .mapNotNull { it.kcal }
            .average().toInt()
    }

    private fun diffToPreviousWeekWeight(): Double? {
        return if (avgWeightPreviousWeek == null) null else avgWeight - avgWeightPreviousWeek
    }

    private fun diffPercentToPreviousWeekWeight(): Double? {
        return if (avgWeightPreviousWeek == null) null else (1 - avgWeight / avgWeightPreviousWeek) * 100
    }

    private fun diffToPreviousWeekKcal(): Int? {
        return if (avgKcalPreviousWeek == null) null else avgKcal - avgKcalPreviousWeek
    }

    private fun diffPercentToPreviousWeekKcal(): Double? {
        return if (avgKcalPreviousWeek == null) null else (1 - avgKcal.toDouble() / avgKcalPreviousWeek.toDouble()) * 100
    }

    fun diffToPreviousEntryWeight(index: Int): Double? {
        val currentWeight: Double? = currentWeekEntries[index].weightKg
        val previousWeight: Double? = getPreviousEntry(index)?.weightKg
        return if (currentWeight != null && previousWeight != null) currentWeight - previousWeight else null
    }

    fun diffToPreviousEntryKcal(index: Int): Int? {
        val currentKcal: Int? = currentWeekEntries[index].kcal
        val previousKcal: Int? = getPreviousEntry(index)?.kcal
        return if (currentKcal != null && previousKcal != null) currentKcal - previousKcal else null
    }

    fun diffToPreviousEntryWeightPercent(index: Int): Double? {
        val currentWeight: Double? = currentWeekEntries[index].weightKg
        val previousWeight: Double? = getPreviousEntry(index)?.weightKg
        return if (currentWeight != null && previousWeight != null) (1 - currentWeight / previousWeight) else null
    }

    fun diffPercentToPreviousEntryKcalPercent(index: Int): Double? {
        val currentKcal: Double? = currentWeekEntries[index].kcal?.toDouble()
        val previousKcal: Double? = getPreviousEntry(index)?.kcal?.toDouble()
        return if (currentKcal != null && previousKcal != null) (1 - currentKcal / previousKcal) else null
    }
}