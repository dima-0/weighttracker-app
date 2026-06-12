package me.dima.weighttracker.ui.components.switch

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LabeledSwitch(
    label: String,
    initialState: Boolean = true,
    onChecked: (Boolean) -> Unit
) {
    var enabledState: Boolean by remember { mutableStateOf(initialState) }
    Row() {
        Text(
            text = label,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = enabledState,
            onCheckedChange = {
                enabledState = it
                onChecked(enabledState)
            }
        )
    }
}