package com.example.azan

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.R
import com.example.data.local.UserPreferences
import com.example.data.model.PrayerName
import com.example.prayer.PrayerTimeCalculator
import java.util.Calendar
import java.util.TimeZone

object AzanScheduler {
    const val CHANNEL_ID = "noor_salah_azan_channel"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_TIME_LABEL = "extra_time_label"
    const val EXTRA_CITY = "extra_city"
    const val EXTRA_SOUND_STYLE = "extra_sound_style"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.azan_channel_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.azan_channel_desc)
                    enableVibration(true)
                    setSound(null, null) // Sound played cleanly via Azan / RetroSoundEngine
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun scheduleAll(context: Context, prefs: UserPreferences) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val tz = TimeZone.getTimeZone(prefs.timeZoneId)
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance(tz)

        val today = PrayerTimeCalculator.calculateDailyTimes(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            timeZoneId = prefs.timeZoneId,
            method = prefs.calcMethod,
            asrSchool = prefs.asrSchool,
            use24Hour = prefs.use24Hour,
            nowMillis = now,
        )

        val tomorrowCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrow = PrayerTimeCalculator.calculateDailyTimes(
            year = tomorrowCal.get(Calendar.YEAR),
            month = tomorrowCal.get(Calendar.MONTH) + 1,
            day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            timeZoneId = prefs.timeZoneId,
            method = prefs.calcMethod,
            asrSchool = prefs.asrSchool,
            use24Hour = prefs.use24Hour,
            nowMillis = now,
        )

        for (prayer in PrayerName.obligatory) {
            val requestCode = 1000 + prayer.ordinal
            val intent = Intent(context, AzanReceiver::class.java)
            val existing = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (existing != null) {
                alarmManager.cancel(existing)
                existing.cancel()
            }

            if (prayer !in prefs.enabledAzanPrayers) continue

            val leadMillis = prefs.azanLeadMinutes * 60_000L
            val todayEntry = today.firstOrNull { it.prayer == prayer }
            val tomorrowEntry = tomorrow.firstOrNull { it.prayer == prayer }

            val target = when {
                todayEntry != null && todayEntry.epochMillis - leadMillis > now + 5_000L -> todayEntry
                tomorrowEntry != null -> tomorrowEntry
                else -> continue
            }

            val triggerAt = target.epochMillis - leadMillis
            val fireIntent = Intent(context, AzanReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_NAME, prayer.displayName)
                putExtra(EXTRA_TIME_LABEL, target.formattedTime)
                putExtra(EXTRA_CITY, prefs.cityName)
                putExtra(EXTRA_SOUND_STYLE, prefs.azanSoundStyle.id)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                requestCode,
                fireIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            runCatching {
                if (canExact) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                }
            }
        }
    }
}
