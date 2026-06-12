package me.dima.weighttracker.ui.components.filterchip

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import me.dima.weighttracker.ui.components.date.CustomDatePicker
import me.dima.weighttracker.viewmodel.model.filter.FromDateFilter
import me.dima.weighttracker.viewmodel.model.filter.IFilter
import me.dima.weighttracker.viewmodel.model.filter.ToDateFilter
import me.dima.weighttracker.ui.theme.WeightTrackerTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun FromDateFilterChip(
    onDeselect: () -> Unit,
    onSelect: (IFilter) -> Unit,
) {
    DateFilterChip(
        "Von",
        {FromDateFilter(it)},
        onDeselect
    ) { onSelect(it)}
}

@Composable
fun ToDateFilterChip(
    onDeselect: () -> Unit,
    onSelect: (IFilter) -> Unit,
) {
    DateFilterChip(
        "Bis",
        {ToDateFilter(it)},
        onDeselect
        ) { onSelect(it)}
}

@Composable
fun DateFilterChip(
    label: String,
    filterSupplier: (LocalDate) -> IFilter,
    onDeselect: () -> Unit,
    onSelect: (IFilter) -> Unit,
) {
    val formatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }
    var selectedState: Boolean by remember { mutableStateOf(false) }
    var dialogOpenState: Boolean by remember { mutableStateOf(false) }
    var selectedDateState: LocalDate? by remember { mutableStateOf(null) }

    FilterChip(
        onClick = { dialogOpenState = true },
        label = {
            Text(label + (if (selectedDateState != null) ": %s".format(selectedDateState!!.format(formatter)) else ""))
        },
        selected = selectedState,
        leadingIcon = {
            if (selectedState) {
                Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = "Selected",
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        }
    )
    if (dialogOpenState) {
        CustomDatePicker({
            dialogOpenState = false
        }, {
            selectedDateState = null
            dialogOpenState = false
            selectedState = false
            onDeselect()
        }, {
            selectedDateState = it
            dialogOpenState = false
            selectedState = true
            onSelect(filterSupplier(it))
        }, selectedDateState ?: LocalDate.now())
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CurrentYearFilterChipPreviewFrom() {
    WeightTrackerTheme {
        FromDateFilterChip({}) {}
    }
}