package com.example.powernetworkapppr5

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.powernetworkapppr5.composables.ChartsScreen
import com.example.powernetworkapppr5.composables.CustomSensorScreen
import com.example.powernetworkapppr5.composables.DisplayModeSelector
import com.example.powernetworkapppr5.composables.NotificationsScreen
import com.example.powernetworkapppr5.composables.SensorsScreen
import com.example.powernetworkapppr5.ui.theme.PowerNetworkAppPr5Theme

class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            val msg = if (isGranted) "Дозвіл на сповіщення надано" else "Дозвіл на сповіщення відхилено"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Фіксуємо портретну орієнтацію для коректної роботи сенсорів (Заняття 20)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        // Отримуємо системний менеджер сенсорів та необхідні датчики
        val sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        // Створюємо канали сповіщень та запитуємо дозвіл для Android 13+
        createNotificationChannels()
        ensureNotificationPermission()

        setContent {
            PowerNetworkAppPr5Theme {
                var displayFor by remember { mutableStateOf(DisplayFor.SENSORS_17) }

                Surface(modifier = Modifier.fillMaxSize()) {
                    Column {
                        DisplayModeSelector(
                            selected = displayFor,
                            onSelectedChange = { displayFor = it }
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        when (displayFor) {
                            DisplayFor.SENSORS_17 -> SensorsScreen(
                                sensorManager = sensorManager,
                                sensors = listOf(accelerometer, lightSensor)
                            )
                            DisplayFor.NOTIFICATIONS_18 -> NotificationsScreen()
                            DisplayFor.CHARTS_19 -> ChartsScreen()
                            DisplayFor.CUSTOM_UI_20 -> CustomSensorScreen(
                                sensorManager = sensorManager,
                                accelerometer = accelerometer,
                                gyroscope = gyroscope
                            )
                        }
                    }
                }
            }
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            val basicChannel = NotificationChannel(
                "network_basic",
                "Базові сповіщення мережі",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Загальні повідомлення про стан ЛЕП" }

            val tempChannel = NotificationChannel(
                "network_temp",
                "Температура та перевантаження",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Критичні сповіщення про нагрів ліній електропередач" }

            val actionChannel = NotificationChannel(
                "network_action",
                "Планові перевірки",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Нагадування про перевірку вимикачів та трансформаторів" }

            val interactiveChannel = NotificationChannel(
                "network_interactive",
                "Інтерактивні сповіщення диспетчера",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Сповіщення з кнопками підтвердження або відкладення" }

            manager.createNotificationChannel(basicChannel)
            manager.createNotificationChannel(tempChannel)
            manager.createNotificationChannel(actionChannel)
            manager.createNotificationChannel(interactiveChannel)
        }
    }

    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}