package me.dima.weighttracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.dima.weighttracker.R
import me.dima.weighttracker.data.DailyEntry
import me.dima.weighttracker.ui.theme.CardShape
import me.dima.weighttracker.ui.theme.WeightTrackerTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

private enum class FilterMode { NONE, RANGE, WEEK }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightHistoryScreen(
    entries: List<DailyEntry>,
    onEditEntry: (String) -> Unit
) {
    val formatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }
    val weekFields = remember { WeekFields.of(Locale.GERMANY) }

    var filterMode by remember { mutableStateOf(FilterMode.NONE) }
    var rangeFrom by remember { mutableStateOf<LocalDate?>(null) }
    var rangeTo by remember { mutableStateOf<LocalDate?>(null) }
    var filterWeek by remember { mutableIntStateOf(0) }
    var filterYear by remember { mutableIntStateOf(LocalDate.now().year) }

    // DatePicker state: 0=none, 1=from, 2=to
    var datePickerTarget by remember { mutableIntStateOf(0) }

    val filteredEntries by remember(entries, filterMode, rangeFrom, rangeTo, filterWeek, filterYear) {
        derivedStateOf {
            when (filterMode) {
                FilterMode.NONE -> entries
                FilterMode.RANGE -> {
                    val from = rangeFrom ?: LocalDate.MIN
                    val to = rangeTo ?: LocalDate.MAX
                    entries.filter { it.date in from..to }
                }
                FilterMode.WEEK -> {
                    if (filterWeek <= 0) entries
                    else entries.filter {
                        it.date.get(weekFields.weekOfWeekBasedYear()) == filterWeek &&
                                it.date.get(weekFields.weekBasedYear()) == filterYear
                    }
                }
            }
        }
    }

    // Group by week
    val grouped by remember(filteredEntries) {
        derivedStateOf {
            filteredEntries
                .sortedByDescending { it.date }
                .groupBy { entry ->
                    val week = entry.date.get(weekFields.weekOfWeekBasedYear())
                    val year = entry.date.get(weekFields.weekBasedYear())
                    year to week
                }
        }
    }

    // Available weeks for dropdown
    val availableWeeks by remember(entries) {
        derivedStateOf {
            entries.map { entry ->
                val w = entry.date.get(weekFields.weekOfWeekBasedYear())
                val y = entry.date.get(weekFields.weekBasedYear())
                y to w
            }.distinct().sortedWith(compareByDescending<Pair<Int, Int>> { it.first }.thenByDescending { it.second })
        }
    }

    // Filter mode dropdown
    var filterExpanded by remember { mutableStateOf(false) }

    if (datePickerTarget != 0) {
        val initial = (if (datePickerTarget == 1) rangeFrom else rangeTo) ?: LocalDate.now()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initial.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { datePickerTarget = 0 },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        if (datePickerTarget == 1) rangeFrom = date else rangeTo = date
                    }
                    datePickerTarget = 0
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { datePickerTarget = 0 }) {
                    Text(stringResource(R.string.reset_filter))
                }
            }
        ) {
            DatePicker(state = datePickerState)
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

        // Filter controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CurrentYearFilterChip(isSelectedInitially = true) { }
            ExposedDropdownMenuBox(
                expanded = filterExpanded,
                onExpandedChange = { filterExpanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = when (filterMode) {
                        FilterMode.NONE -> stringResource(R.string.all_entries)
                        FilterMode.RANGE -> stringResource(R.string.filter_by_range)
                        FilterMode.WEEK -> stringResource(R.string.filter_by_week)
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.filter)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filterExpanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = filterExpanded,
                    onDismissRequest = { filterExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.all_entries)) },
                        onClick = { filterMode = FilterMode.NONE; filterExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_by_range)) },
                        onClick = { filterMode = FilterMode.RANGE; filterExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_by_week)) },
                        onClick = { filterMode = FilterMode.WEEK; filterExpanded = false }
                    )
                }
            }

            if (filterMode != FilterMode.NONE) {
                IconButton(onClick = {
                    filterMode = FilterMode.NONE
                    rangeFrom = null
                    rangeTo = null
                    filterWeek = 0
                }) {
                    Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.reset_filter))
                }
            }
        }

        // Range filter inputs
        if (filterMode == FilterMode.RANGE) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = rangeFrom?.format(formatter) ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.from)) },
                    trailingIcon = {
                        IconButton(onClick = { datePickerTarget = 1 }) {
                            Icon(Icons.Default.DateRange, contentDescription = null)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clickable { datePickerTarget = 1 }
                )
                OutlinedTextField(
                    value = rangeTo?.format(formatter) ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.to)) },
                    trailingIcon = {
                        IconButton(onClick = { datePickerTarget = 2 }) {
                            Icon(Icons.Default.DateRange, contentDescription = null)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clickable { datePickerTarget = 2 }
                )
            }
        }

        // Week filter
        if (filterMode == FilterMode.WEEK && availableWeeks.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            var weekExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = weekExpanded,
                onExpandedChange = { weekExpanded = it }
            ) {
                OutlinedTextField(
                    value = if (filterWeek > 0) "KW $filterWeek / $filterYear" else stringResource(R.string.filter_by_week),
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = weekExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = weekExpanded,
                    onDismissRequest = { weekExpanded = false }
                ) {
                    availableWeeks.forEach { (year, week) ->
                        DropdownMenuItem(
                            text = { Text("KW $week / $year") },
                            onClick = {
                                filterWeek = week
                                filterYear = year
                                weekExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filteredEntries.isEmpty()) {
            Text(
                stringResource(R.string.no_entries),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 32.dp)
            )
        } else {
            LazyColumn (modifier = Modifier.fillMaxSize()) {
                grouped.entries.forEachIndexed { index, entry ->
                    val (year, week) = entry.key
                    item(key = "header_${year}_$week") {
                        WeekView(year, week, entry.value, index == 0, onEditEntry = onEditEntry)
                    }
                }
            }
        }
    }
}

@Composable
fun CurrentYearFilterChip(
    isSelectedInitially: Boolean = true,
    onSelect: (Boolean) -> Unit,
) {
    var selected: Boolean by remember { mutableStateOf(isSelectedInitially) }

    FilterChip(
        onClick = {
            selected != selected
            onSelect(selected)
        },
        label = {
            Text("aktuelles Jahr")
        },
        selected = selected,
        leadingIcon = {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = "Selected",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        }
    )
}

@Composable
fun DateRangeFilterChip(
    isSelectedInitially: Boolean = true,
    onSelect: (LocalDate, LocalDate) -> Unit,
) {
    var selected: Boolean by remember { mutableStateOf(isSelectedInitially) }
    var fromDate: LocalDate? by remember { mutableStateOf(null) }
    var toDate: LocalDate? by remember { mutableStateOf(null) }

    FilterChip(
        onClick = {
            selected != selected
        },
        label = {
            Text("Zeitspanne")
        },
        selected = selected,
        leadingIcon = {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = "Selected",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        }
    )
}

@Composable
fun DateRangeFilterInputDialog(
    fromDateInitialValue: LocalDate?,
    toDateInitialValue: LocalDate?,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate) -> Unit
) {

}


@Composable
fun WeekView (
    year: Int,
    week: Int,
    weekEntries: List<DailyEntry>,
    isExpandedInitially: Boolean = false,
    onEditEntry: (String) -> Unit
) {
    val formatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }
    val avgWeight = weekEntries
        .mapNotNull { it.weightKg }
        .average()
    val avgKcal = weekEntries
        .mapNotNull { it.kcal }
        .average()
    var expanded by remember { mutableStateOf(isExpandedInitially) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {expanded = !expanded}
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .padding(vertical = 4.dp),
                shape = CardShape.left,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = "KW $week · $year",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .fillMaxWidth()
                )
            }
            Card(
                shape = CardShape.right,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                val avgWeightText = stringResource(R.string.weight_format, avgWeight)
                val avgKcalText = stringResource(R.string.kcal_format, avgKcal.toInt())
                Text(
                    text = "⌀ $avgWeightText · $avgKcalText",
                    textAlign = TextAlign.Center,

                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .fillMaxWidth()
                )
            }
        }
        if (expanded) {
            weekEntries.forEachIndexed { index, entry ->
                ListItem(
                    headlineContent = {
                        Row {
                            entry.weightKg?.let {
                                Text(stringResource(R.string.weight_format, it))
                                Spacer(Modifier.width(12.dp))
                            }
                            entry.kcal?.let {
                                Text(stringResource(R.string.kcal_format, it))
                            }
                        }
                    },
                    supportingContent = { Text(entry.date.format(formatter)) },
                    modifier = Modifier.clickable { onEditEntry(entry.id) }
                )
                if (index < weekEntries.size - 1) {
                    HorizontalDivider()
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WeightHistoryScreenPreview() {
    val sampleEntries = listOf(
        DailyEntry(id = "1", date = LocalDate.of(2025, 1, 6), weightKg = 82.5, kcal = 2100),
        DailyEntry(id = "2", date = LocalDate.of(2025, 1, 7), weightKg = 82.3, kcal = 1950),
        DailyEntry(id = "3", date = LocalDate.of(2025, 1, 8), weightKg = 82.0, kcal = 2200),
        DailyEntry(id = "4", date = LocalDate.of(2025, 1, 13), weightKg = 81.5, kcal = 2000),
        DailyEntry(id = "5", date = LocalDate.of(2025, 1, 14), weightKg = 81.2, kcal = 1800),
    )
    WeightTrackerTheme {
        WeightHistoryScreen(entries = sampleEntries, onEditEntry = {})
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WeightHistoryScreenEmptyPreview() {
    WeightTrackerTheme {
        WeightHistoryScreen(entries = emptyList(), onEditEntry = {})
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WeekViewPreviewExpanded() {
    val sampleEntries = listOf(
        DailyEntry(id = "1", date = LocalDate.of(2025, 1, 6), weightKg = 82.5, kcal = 2100),
        DailyEntry(id = "2", date = LocalDate.of(2025, 1, 7), weightKg = 82.3, kcal = 1950),
        DailyEntry(id = "3", date = LocalDate.of(2025, 1, 8), weightKg = 82.0, kcal = 2200),
        DailyEntry(id = "4", date = LocalDate.of(2025, 1, 13), weightKg = 81.5, kcal = 2000),
        DailyEntry(id = "5", date = LocalDate.of(2025, 1, 14), weightKg = 81.2, kcal = 1800),
    )
    WeightTrackerTheme {
        WeekView(2021, 12, sampleEntries, true) { }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WeekViewPreviewHidden() {
    val sampleEntries = listOf(
        DailyEntry(id = "1", date = LocalDate.of(2025, 1, 6), weightKg = 82.5, kcal = 2100),
        DailyEntry(id = "2", date = LocalDate.of(2025, 1, 7), weightKg = 82.3, kcal = 1950),
        DailyEntry(id = "3", date = LocalDate.of(2025, 1, 8), weightKg = 82.0, kcal = 2200),
        DailyEntry(id = "4", date = LocalDate.of(2025, 1, 13), weightKg = 81.5, kcal = 2000),
        DailyEntry(id = "5", date = LocalDate.of(2025, 1, 14), weightKg = 81.2, kcal = 1800),
    )
    WeightTrackerTheme {
        WeekView(2021, 12, sampleEntries) { }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CurrentYearFilterChipPreview() {
    WeightTrackerTheme {
        CurrentYearFilterChip(true, {})
    }
}
