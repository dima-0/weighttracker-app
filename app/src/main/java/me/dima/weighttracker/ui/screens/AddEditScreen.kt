package me.dima.weighttracker.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.dima.weighttracker.R
import me.dima.weighttracker.data.DailyEntry
import me.dima.weighttracker.ui.theme.WeightTrackerTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    existingEntry: DailyEntry? = null,
    onSave: (DailyEntry) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val isEdit = existingEntry != null
    val formatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }
    val context = LocalContext.current

    var selectedDate by remember { mutableStateOf(existingEntry?.date ?: LocalDate.now()) }
    var weightInput by remember { mutableStateOf(existingEntry?.weightKg?.toString() ?: "") }
    var kcalInput by remember { mutableStateOf(existingEntry?.kcal?.toString() ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(ZoneId.of("UTC"))
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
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
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(if (isEdit) R.string.edit_entry else R.string.new_entry),
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(Modifier.height(24.dp))

        // Date selector
        OutlinedTextField(
            value = selectedDate.format(formatter),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.date_label)) },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.pick_date))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true }
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = weightInput,
            onValueChange = { weightInput = it },
            label = { Text(stringResource(R.string.weight_kg_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = kcalInput,
            onValueChange = { kcalInput = it },
            label = { Text(stringResource(R.string.kcal_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val weight = weightInput.trim().replace(",", ".").toDoubleOrNull()
                val kcal = kcalInput.trim().toIntOrNull()
                if (weight == null && kcal == null) {
                    Toast.makeText(context, context.getString(R.string.invalid_input), Toast.LENGTH_SHORT).show()
                    return@Button
                }
                val entry = DailyEntry(
                    id = existingEntry?.id ?: DailyEntry().id,
                    date = selectedDate,
                    weightKg = weight,
                    kcal = kcal
                )
                onSave(entry)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(if (isEdit) R.string.update else R.string.save))
        }

        if (isEdit && onDelete != null) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onDelete(existingEntry!!.id) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(stringResource(R.string.delete))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AddEditScreenNewPreview() {
    WeightTrackerTheme {
        AddEditScreen(onSave = {})
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AddEditScreenEditPreview() {
    WeightTrackerTheme {
        AddEditScreen(
            existingEntry = DailyEntry(
                id = "1",
                date = LocalDate.of(2025, 1, 10),
                weightKg = 82.5,
                kcal = 2100
            ),
            onSave = {},
            onDelete = {}
        )
    }
}
