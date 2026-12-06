package com.example.powernetworkapppr5.composables

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

/**
 * Заняття №17: Панель моніторингу сенсорів у реальному часі з вибором датчиків
 * та пороговим значенням для індикації аварійного перевищення.
 */
@Composable
fun SensorsScreen(
    sensorManager: SensorManager,
    sensors: List<Sensor?>
) {
    val availableSensors = remember(sensors) { sensors.filterNotNull() }

    // Стан поточних показань сенсорів
    var sensorValues by remember { mutableStateOf(mapOf<String, Float>()) }
    // Стан увімкнених сенсорів для відображення
    var enabledSensors by remember {
        mutableStateOf(availableSensors.associate { it.name to true })
    }
    // Порогове значення для попередження
    var threshold by remember { mutableStateOf(12f) }

    // Реєстрація слухачів SensorEventListener через DisposableEffect
    DisposableEffect(availableSensors) {
        val listeners = availableSensors.map { sensor ->
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    event?.let { ev ->
                        val value = when (sensor.type) {
                            Sensor.TYPE_ACCELEROMETER -> sqrt(
                                ev.values[0] * ev.values[0] +
                                        ev.values[1] * ev.values[1] +
                                        ev.values[2] * ev.values[2]
                            )
                            Sensor.TYPE_LIGHT -> ev.values[0]
                            else -> ev.values.firstOrNull() ?: 0f
                        }
                        sensorValues = sensorValues.toMutableMap().apply {
                            this[sensor.name] = value
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            listener
        }

        onDispose {
            listeners.forEach { sensorManager.unregisterListener(it) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Моніторинг сенсорів опори ЛЕП (Заняття 17)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text("Порогове значення тривоги: ${"%.2f".format(threshold)}")
        Slider(
            value = threshold,
            onValueChange = { threshold = it },
            valueRange = 0f..50f,
            steps = 24
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text("Активні датчики:", style = MaterialTheme.typography.labelLarge)

        availableSensors.forEach { sensor ->
            val checked = enabledSensors[sensor.name] ?: true
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { isChecked ->
                        enabledSensors = enabledSensors.toMutableMap().apply {
                            this[sensor.name] = isChecked
                        }
                    }
                )
                val roleLabel = when (sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> "Вібрація опори ЛЕП (${sensor.name})"
                    Sensor.TYPE_LIGHT -> "Зовнішня інсоляція проводу (${sensor.name})"
                    else -> sensor.name
                }
                Text(text = roleLabel, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val visibleList = availableSensors.filter { enabledSensors[it.name] == true }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visibleList) { sensor ->
                val value = sensorValues[sensor.name] ?: 0f
                val isOverThreshold = value > threshold
                val unit = if (sensor.type == Sensor.TYPE_ACCELEROMETER) "m/s²" else "lx"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOverThreshold)
                            MaterialTheme.colorScheme.errorContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sensor.name, fontWeight = FontWeight.Bold)
                            Text("Показник: ${"%.2f".format(value)} $unit")
                        }
                        if (isOverThreshold) {
                            Text(
                                text = "ПЕРЕВИЩЕННЯ",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}