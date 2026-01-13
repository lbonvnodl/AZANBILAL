package com.example.azanbilal.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.azanbilal.R

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("PRAYER_NAME") ?: "الصلاة"
        val prayerTime = intent.getStringExtra("PRAYER_TIME") ?: ""

        showNotification(context, prayerName, prayerTime)
    }

    private fun showNotification(context: Context, name: String, time: String) {
        val channelId = "prayer_notifications"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "مواقيت الصلاة",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إشعارات دخول وقت الصلاة"
                setSound(null, null)
                enableVibration(false)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // تأكد من وجود أيقونة مناسبة
            .setContentTitle("حان الآن وقت صلاة $name")
            .setContentText("وقت الأذان: $time")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setSilent(true)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(name.hashCode(), notification)
    }
}
