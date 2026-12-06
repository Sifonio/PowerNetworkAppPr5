package com.example.powernetworkapppr5.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat

/**
 * BroadcastReceiver для обробки кнопок дій безпосередньо зі сповіщення (Заняття 18).
 */
class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notificationId = intent.getIntExtra("notification_id", -1)
        val manager = NotificationManagerCompat.from(context)

        when (intent.action) {
            "CONFIRM" -> {
                Toast.makeText(context, "Подію на ЛЕП підтверджено диспетчером", Toast.LENGTH_SHORT).show()
                if (notificationId != -1) manager.cancel(notificationId)
            }
            "SNOOZE" -> {
                Toast.makeText(context, "Сповіщення відкладено", Toast.LENGTH_SHORT).show()
                if (notificationId != -1) manager.cancel(notificationId)
            }
        }
    }
}