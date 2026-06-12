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
import me.dima.weighttracker.viewmodel.model.filter.IFilter
import me.dima.weighttracker.viewmodel.model.filter.CurrentYearFilter
import me.dima.weighttracker.ui.theme.WeightTrackerTheme

@Composable
fun CurrentYearFilterChip(
    onDeselect: () -> Unit,
    onSelect: (IFilter) -> Unit,
) {
    var selectedState: Boolean by remember { mutableStateOf(true) }

    FilterChip(
        onClick = {
            selectedState = !selectedState
            if (selectedState) {
                onSelect(CurrentYearFilter())
            } else {
                onDeselect()
            }
        },
        label = {
            Text("aktuelles Jahr")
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
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CurrentYearFilterChipPreview() {
    WeightTrackerTheme {
        CurrentYearFilterChip({}) {}
    }
}