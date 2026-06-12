package me.dima.weighttracker.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.dima.weighttracker.R
import me.dima.weighttracker.data.model.DailyEntry
import me.dima.weighttracker.ui.components.filterchip.CurrentYearFilterChip
import me.dima.weighttracker.ui.components.filterchip.FromDateFilterChip
import me.dima.weighttracker.ui.components.filterchip.ToDateFilterChip
import me.dima.weighttracker.viewmodel.model.filter.CurrentYearFilter
import me.dima.weighttracker.viewmodel.model.filter.FromDateFilter
import me.dima.weighttracker.viewmodel.model.filter.IFilter
import me.dima.weighttracker.viewmodel.model.filter.ToDateFilter
import me.dima.weighttracker.ui.components.filterchip.processor.FilterProcessor
import me.dima.weighttracker.ui.components.history.WeekView
import me.dima.weighttracker.ui.components.switch.LabeledSwitch
import java.time.temporal.WeekFields
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightHistoryScreen(
    entries: List<DailyEntry>,
    onEditEntry: (String) -> Unit
) {
    var hideOldEntriesState by remember { mutableStateOf(true) }
    val selectedFiltersState = remember { mutableStateListOf<IFilter>(CurrentYearFilter()) }
    val filterProcessor = FilterProcessor(selectedFiltersState)
    // Group by week
    val weekFields = remember { WeekFields.of(Locale.GERMANY) }
    val grouped by remember(entries, selectedFiltersState, hideOldEntriesState) {
        derivedStateOf {
            entries
                .filter { filterProcessor.filters.map {filter ->  filter.apply(it) }.fold(true){a,b -> a && b} }
                .sortedByDescending { it.date }
                .groupBy { entry ->
                    val week = entry.date.get(weekFields.weekOfWeekBasedYear())
                    val year = entry.date.get(weekFields.weekBasedYear())
                    year to week
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp)
    ) {
        Text(
            stringResource(R.string.nav_history),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LabeledSwitch(label = "alte Einträge verstecken", initialState = hideOldEntriesState) { hideOldEntriesState = it }
        Row(
        ) {
            CurrentYearFilterChip({filterProcessor.deselectFilter(CurrentYearFilter::class)}) { filterProcessor.selectFilter(it)}
            Spacer(modifier = Modifier.width(12.dp))
            FromDateFilterChip({filterProcessor.deselectFilter(FromDateFilter::class)}) { filterProcessor.selectFilter(it)}
            Spacer(modifier = Modifier.width(12.dp))
            ToDateFilterChip({filterProcessor.deselectFilter(ToDateFilter::class)}) { filterProcessor.selectFilter(it)}
        }

        Spacer(Modifier.height(12.dp))

        if (grouped.isEmpty()) {
            Text(
                stringResource(R.string.no_entries),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 32.dp)
            )
        } else {
            LazyColumn (modifier = Modifier.fillMaxSize()) {
                var lastEntry:  Map.Entry<Pair<Int, Int>, List<DailyEntry>>? = null
                grouped.entries.forEachIndexed { index, entry ->
                    val (year, week) = entry.key
                    val previousWeek = grouped.entries.elementAtOrNull(index + 1)?.value ?: listOf()
                    item(key = "header_${year}_$week") {
                        WeekView(
                            year,
                            week,
                            entry.value,
                            onEditEntry = onEditEntry,
                            previousWeek,
                            !hideOldEntriesState || index == 0
                        )
                    }
                    lastEntry = entry
                }
            }
        }
    }
}
