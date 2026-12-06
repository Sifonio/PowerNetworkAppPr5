package com.example.powernetworkapppr5.composables

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.powernetworkapppr5.DisplayFor

@Composable
fun DisplayModeSelector(
    selected: DisplayFor,
    onSelectedChange: (DisplayFor) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(top = 32.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Практична 5: Мережа передачі електроенергії",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModeTabButton(
                text = "17: Сенсори",
                isSelected = selected == DisplayFor.SENSORS_17,
                modifier = Modifier.weight(1f)
            ) { onSelectedChange(DisplayFor.SENSORS_17) }

            ModeTabButton(
                text = "18: Сповіщення",
                isSelected = selected == DisplayFor.NOTIFICATIONS_18,
                modifier = Modifier.weight(1f)
            ) { onSelectedChange(DisplayFor.NOTIFICATIONS_18) }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModeTabButton(
                text = "19: Графіки",
                isSelected = selected == DisplayFor.CHARTS_19,
                modifier = Modifier.weight(1f)
            ) { onSelectedChange(DisplayFor.CHARTS_19) }

            ModeTabButton(
                text = "20: Кастом UI",
                isSelected = selected == DisplayFor.CUSTOM_UI_20,
                modifier = Modifier.weight(1f)
            ) { onSelectedChange(DisplayFor.CUSTOM_UI_20) }
        }
    }
}

@Composable
private fun ModeTabButton(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isSelected,
        modifier = modifier
    ) {
        Text(text)
    }
}