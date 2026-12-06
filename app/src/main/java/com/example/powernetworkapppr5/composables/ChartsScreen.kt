package com.example.powernetworkapppr5.composables

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.CombinedChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.CombinedData
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import kotlin.random.Random

/**
 * Заняття №19: Комбінований інтерактивний графік (Bar + Line) передачі електроенергії
 * з перемиканням часових інтервалів, масштабуванням та підказками (tooltip).
 */
@Composable
fun ChartsScreen() {
    var interval by remember { mutableStateOf("Години") }
    var selectedValue by remember { mutableStateOf<Pair<String, Float>?>(null) }
    val intervals = listOf("Години", "Дні", "Тижні")

    // Генеруємо стабільні дані залежно від обраного часового інтервалу
    val chartDataset = remember(interval) {
        val random = Random(321)
        val labels: List<String>
        val values: List<Float>

        when (interval) {
            "Години" -> {
                labels = (0..23).map { "$it:00" }
                values = labels.map { 180f + random.nextFloat() * 220f }
            }
            "Дні" -> {
                labels = (1..7).map { "День $it" }
                values = labels.map { 320f + random.nextFloat() * 180f }
            }
            else -> {
                labels = (1..4).map { "Тиждень $it" }
                values = labels.map { 410f + random.nextFloat() * 190f }
            }
        }
        labels to values
    }

    val (labels, values) = chartDataset
    val avgLoad = values.average()
    val peakLoad = values.maxOrNull() ?: 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Графік навантаження електромережі (Заняття 19)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))

        // Додаткові аналітичні показники (середнє та пікове навантаження)
        Text(
            text = "Середнє: ${"%.1f".format(avgLoad)} МВт | Пікове: ${"%.1f".format(peakLoad)} МВт",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Перемикач часових інтервалів
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            intervals.forEach { item ->
                Button(
                    onClick = {
                        interval = item
                        selectedValue = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (interval == item)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(item)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
        ) {
            AndroidView(
                factory = { context ->
                    CombinedChart(context).apply {
                        description.text = "Передача потужності (МВт)"
                        setTouchEnabled(true)
                        setPinchZoom(true)
                        setScaleEnabled(true)
                        axisRight.isEnabled = false
                        xAxis.granularity = 1f
                        xAxis.isGranularityEnabled = true
                    }
                },
                update = { chart ->
                    val barEntries = values.mapIndexed { i, v -> BarEntry(i.toFloat(), v) }
                    val lineEntries = values.mapIndexed { i, v -> Entry(i.toFloat(), v * 1.05f) }

                    val barDataSet = BarDataSet(barEntries, "Фактичне навантаження (МВт)").apply {
                        color = AndroidColor.rgb(63, 81, 181)
                        valueTextColor = AndroidColor.BLACK
                        valueTextSize = 9f
                        isHighlightEnabled = true
                    }

                    val lineDataSet = LineDataSet(lineEntries, "Прогнозний ліміт (МВт)").apply {
                        color = AndroidColor.RED
                        lineWidth = 2.5f
                        setDrawCircles(true)
                        setDrawValues(false)
                        mode = LineDataSet.Mode.CUBIC_BEZIER
                    }

                    val combinedData = CombinedData().apply {
                        setData(BarData(barDataSet))
                        setData(LineData(lineDataSet))
                    }

                    chart.data = combinedData
                    chart.xAxis.valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            return labels.getOrNull(value.toInt()) ?: ""
                        }
                    }

                    chart.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                        override fun onValueSelected(e: Entry?, h: Highlight?) {
                            if (e != null) {
                                val label = labels.getOrNull(e.x.toInt()) ?: ""
                                selectedValue = label to e.y
                            }
                        }

                        override fun onNothingSelected() {
                            selectedValue = null
                        }
                    })

                    chart.invalidate()
                },
                modifier = Modifier.fillMaxSize()
            )

            // Інтерактивна підказка (tooltip) при натисканні на точку/стовпчик
            selectedValue?.let { (label, value) ->
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "Інтервал: $label\nПотужність: ${"%.1f".format(value)} МВт",
                        modifier = Modifier.padding(10.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}