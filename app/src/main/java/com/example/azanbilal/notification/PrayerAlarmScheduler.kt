package com.example.azanbilal.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.azanbilal.data.model.PrayerTime
import java.time.LocalDateTime
import java.time.ZoneId

class PrayerAlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    @SuppressLint("ScheduleExactAlarm")
    fun schedule(prayer: PrayerTime) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra("PRAYER_NAME", prayer.name)
            putExtra("PRAYER_TIME", prayer.time.toString())
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            prayer.name.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // تحويل LocalTime إلى Epoch Milli لليوم الحالي
        val triggerTime = LocalDateTime.now()
            .withHour(prayer.time.hour)
            .withMinute(prayer.time.minute)
            .withSecond(0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        // إذا كان الوقت قد مضى، لا نجدوله اليوم (أو نجدوله للغد إذا لزم الأمر)
        if (triggerTime > System.currentTimeMillis()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }
    }

    fun cancelAll(prayers: List<PrayerTime>) {
        prayers.forEach { prayer ->
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                prayer.name.hashCode(),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pendingIntent?.let { alarmManager.cancel(it) }
        }
    }
}
