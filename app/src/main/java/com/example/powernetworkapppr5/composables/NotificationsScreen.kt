package com.example.powernetworkapppr5.composables

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.powernetworkapppr5.receivers.NotificationActionReceiver
import com.example.powernetworkapppr5.receivers.NotificationWorker
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/**
 * Заняття №18: Локальні, заплановані категоризовані та інтерактивні сповіщення
 * для диспетчера мережі передачі електроенергії.
 */
@Composable
fun NotificationsScreen() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Сповіщення диспетчера мережі (Заняття 18)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Базовий рівень: миттєве локальне сповіщення
        Button(
            onClick = { sendBasicNetworkNotification(context) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Миттєве сповіщення про стан ЛЕП")
        }

        // Середній рівень: планування через WorkManager із категоріями/каналами
        Button(
            onClick = {
                scheduleNetworkNotification(
                    context = context,
                    category = "Температура",
                    message = "Нагрів проводу ЛЕП 330 кВ досяг 78°C",
                    channelId = "network_temp",
                    delaySeconds = 5
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Запланувати: Температура проводу (5 сек)")
        }

        Button(
            onClick = {
                scheduleNetworkNotification(
                    context = context,
                    category = "Перевірка",
                    message = "Перевірте елегазовий вимикач на ПС Київська",
                    channelId = "network_action",
                    delaySeconds = 10
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Запланувати: Перевірка підстанції (10 сек)")
        }

        // Просунутий рівень: інтерактивне сповіщення з кнопками дій
        Button(
            onClick = { sendInteractiveNetworkNotification(context) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Інтерактивне сповіщення (Підтвердити / Відкласти)")
        }
    }
}

private fun hasNotificationPermission(context: Context): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
}

private fun sendBasicNetworkNotification(context: Context) {
    val builder = NotificationCompat.Builder(context, "network_basic")
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Мережа передачі електроенергії")
        .setContentText("Оновлено телеметрію навантаження магістральних ЛЕП")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)

    if (hasNotificationPermission(context)) {
        NotificationManagerCompat.from(context).notify(Random.nextInt(), builder.build())
    }
}

private fun scheduleNetworkNotification(
    context: Context,
    category: String,
    message: String,
    channelId: String,
    delaySeconds: Int
) {
    val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
        .setInitialDelay(delaySeconds.toLong(), TimeUnit.SECONDS)
        .setInputData(
            workDataOf(
                "title" to "ЛЕП - $category",
                "message" to message,
                "channel" to channelId
            )
        )
        .build()

    WorkManager.getInstance(context).enqueue(workRequest)
    Toast.makeText(
        context,
        "Сповіщення «$category» заплановано на $delaySeconds секунд",
        Toast.LENGTH_SHORT
    ).show()
}

private fun sendInteractiveNetworkNotification(context: Context) {
    val notificationId = 2001

    val confirmIntent = Intent(context, NotificationActionReceiver::class.java).apply {
        action = "CONFIRM"
        putExtra("notification_id", notificationId)
    }
    val confirmPending = PendingIntent.getBroadcast(
        context,
        notificationId + 1,
        confirmIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
        action = "SNOOZE"
        putExtra("notification_id", notificationId)
    }
    val snoozePending = PendingIntent.getBroadcast(
        context,
        notificationId + 2,
        snoozeIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val builder = NotificationCompat.Builder(context, "network_interactive")
        .setSmallIcon(android.R.drawable.ic_dialog_alert)
        .setContentTitle("Аварійне попередження ЛЕП 750 кВ")
        .setContentText("Зафіксовано перевантаження транзитної лінії. Підтвердити перемикання?")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .addAction(android.R.drawable.ic_input_add, "Підтвердити", confirmPending)
        .addAction(android.R.drawable.ic_delete, "Відкласти", snoozePending)

    if (hasNotificationPermission(context)) {
        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }
}