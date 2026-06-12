package me.dima.weighttracker.ui.components.date

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import me.dima.weighttracker.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDatePicker(
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
    initialDate: LocalDate
) {
    val selectedDateState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest =  onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val selectedDate = selectedDateState.selectedDateMillis!!.let { Instant.ofEpochMilli(it).atZone(ZoneId.of("UTC")).toLocalDate()}
                onConfirm(selectedDate)
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onReset) {
                Text(stringResource(R.string.reset_filter))
            }
        }
    ) { DatePicker(state = selectedDateState) }
}