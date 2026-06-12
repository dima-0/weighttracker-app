package me.dima.weighttracker.ui.components.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import me.dima.weighttracker.R
import me.dima.weighttracker.data.model.DailyEntry
import me.dima.weighttracker.ui.theme.CardShape
import me.dima.weighttracker.ui.utils.DateUtils

@Composable
fun WeekView (
    year: Int,
    week: Int,
    weekEntries: List<DailyEntry>,
    onEditEntry: (String) -> Unit,
    previousWeekEntries: List<DailyEntry> = listOf(),
    isExpanded: Boolean = false
) {
    val avgWeight = weekEntries
        .mapNotNull { it.weightKg }
        .average()
    val avgKcal = weekEntries
        .mapNotNull { it.kcal }
        .average()
    var expanded by remember(isExpanded) { mutableStateOf(isExpanded)}
    val calculator by remember (weekEntries, previousWeekEntries){ mutableStateOf(WeekViewCalculator(weekEntries, previousWeekEntries)) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    expanded = !expanded
                }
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
                val avgWeightText = stringResource(R.string.weight_format, calculator.avgWeight)
                val avgKcalText = stringResource(R.string.kcal_format, calculator.avgKcal)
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
                        Column {
                            entry.weightKg?.let {
                                Row {
                                    Text("Gewicht: ${stringResource(R.string.weight_format, it)}")
                                    Spacer(Modifier.width(12.dp))
                                    val diff: Double? = calculator.diffToPreviousEntryWeight(index)
                                    if (diff != null) {
                                        Text("Differenz: ${stringResource(R.string.weight_format, diff)}")
                                    }
                                }
                            }
                            entry.kcal?.let {
                                Text("Kalorien ${stringResource(R.string.kcal_format, it)}")
                            }
                        }
                    },
                    supportingContent = { Text(entry.date.format(DateUtils.DATE_FORMAT)) },
                    modifier = Modifier.clickable { onEditEntry(entry.id) }
                )
                if (index < weekEntries.size - 1) {
                    HorizontalDivider()
                }
            }
        }
    }
}