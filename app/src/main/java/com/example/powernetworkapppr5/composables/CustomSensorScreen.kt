package com.example.powernetworkapppr5.composables

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Заняття №20: Користувацький Compose-компонент на Canvas для візуалізації
 * даних акселерометра та гіроскопа (контроль відхилення та коливань опори ЛЕП).
 */
@Composable
fun CustomSensorScreen(
    sensorManager: SensorManager,
    accelerometer: Sensor?,
    gyroscope: Sensor?
) {
    var accelX by remember { mutableStateOf(0f) }
    var accelY by remember { mutableStateOf(0f) }
    var gyroZ by remember { mutableStateOf(0f) }

    // Параметри налаштування користувацького компонента (масштаб та колір вектора)
    var vectorScale by remember { mutableStateOf(10f) }
    var accentColor by remember { mutableStateOf(Color(0xFF1565C0)) }

    DisposableEffect(accelerometer, gyroscope) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    when (it.sensor.type) {
                        Sensor.TYPE_ACCELEROMETER -> {
                            accelX = it.values[0]
                            accelY = it.values[1]
                        }
                        Sensor.TYPE_GYROSCOPE -> {
                            gyroZ = it.values[2]
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        accelerometer?.also {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }
        gyroscope?.also {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val tiltMagnitude = sqrt(accelX * accelX + accelY * accelY)

    // Плавна анімація показників сенсорів
    val animatedX by animateFloatAsState(targetValue = accelX, animationSpec = tween(150), label = "accelX")
    val animatedY by animateFloatAsState(targetValue = accelY, animationSpec = tween(150), label = "accelY")
    val animatedGyro by animateFloatAsState(targetValue = gyroZ, animationSpec = tween(150), label = "gyroZ")
    val animatedTilt by animateFloatAsState(targetValue = tiltMagnitude, animationSpec = tween(150), label = "tilt")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Індикатор відхилення опори ЛЕП (Заняття 20)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))

        Text("Нахил (Accel): X = ${"%.2f".format(animatedX)}, Y = ${"%.2f".format(animatedY)}")
        Text("Коливання (Gyro Z): ${"%.2f".format(animatedGyro)} rad/s | Магнітуда: ${"%.2f".format(animatedTilt)}")

        Spacer(modifier = Modifier.height(16.dp))

        // Користувацький Canvas-компонент: дугова шкала + вектори двох сенсорів
        TowerOscillationGauge(
            tiltMagnitude = animatedTilt,
            accelX = animatedX,
            accelY = animatedY,
            gyroZ = animatedGyro,
            vectorScale = vectorScale,
            vectorColor = accentColor
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Налаштування масштабу вектора
        Text("Масштаб вектора: ${"%.0f".format(vectorScale)}x")
        Slider(
            value = vectorScale,
            onValueChange = { vectorScale = it },
            valueRange = 5f..20f
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Налаштування кольору відображення
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { accentColor = Color(0xFF1565C0) }) { Text("Синій") }
            OutlinedButton(onClick = { accentColor = Color(0xFF2E7D32) }) { Text("Зелений") }
            OutlinedButton(onClick = { accentColor = Color(0xFF6A1B9A) }) { Text("Фіолетовий") }
        }
    }
}

@Composable
private fun TowerOscillationGauge(
    tiltMagnitude: Float,
    accelX: Float,
    accelY: Float,
    gyroZ: Float,
    vectorScale: Float,
    vectorColor: Color
) {
    Canvas(modifier = Modifier.size(220.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2.6f

        // Фонове кільце шкали
        drawArc(
            color = Color.LightGray.copy(alpha = 0.4f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = 18f)
        )

        // Дуга величини нахилу (колір залежить від інтенсивності відхилення)
        val sweepAngle = (tiltMagnitude * 25f).coerceIn(0f, 360f)
        val arcColor = when {
            tiltMagnitude > 11f -> Color.Red
            tiltMagnitude > 7f -> Color(0xFFFF9800)
            else -> Color(0xFF4CAF50)
        }
        drawArc(
            color = arcColor,
            startAngle = -90f,
            sweepAngle = sweepAngle,
            useCenter = false,
            style = Stroke(width = 18f, cap = StrokeCap.Round)
        )

        // Вектор акселерометра (обраний користувачем колір)
        drawLine(
            color = vectorColor,
            start = center,
            end = Offset(
                x = (center.x + accelX * vectorScale).coerceIn(0f, size.width),
                y = (center.y - accelY * vectorScale).coerceIn(0f, size.height)
            ),
            strokeWidth = 7f,
            cap = StrokeCap.Round
        )

        // Вектор гіроскопа (червоний)
        val gyroAngle = atan2(gyroZ, 1f)
        drawLine(
            color = Color.Red,
            start = center,
            end = Offset(
                x = center.x + radius * cos(gyroAngle),
                y = center.y + radius * sin(gyroAngle)
            ),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )

        // Центральна точка опори
        drawCircle(color = Color.DarkGray, radius = 8f, center = center)
    }
}