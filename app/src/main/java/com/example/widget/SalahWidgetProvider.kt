package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.NoorSalahApp
import com.example.R
import com.example.data.model.PrayerName
import com.example.data.model.PrayerStatus
import com.example.prayer.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class SalahWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateAllWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, SalahWidgetProvider::class.java))
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                updateAllWidgets(context, manager, ids)
            }
        }

        private suspend fun updateAllWidgets(
            context: Context,
            manager: AppWidgetManager,
            appWidgetIds: IntArray,
        ) {
            val app = context.applicationContext as? NoorSalahApp ?: return
            val prefs = app.container.preferencesRepository.getSnapshot()
            val tz = TimeZone.getTimeZone(prefs.timeZoneId)
            val cal = Calendar.getInstance(tz)
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }.format(cal.time)
            val times = PrayerTimeCalculator.calculateDailyTimes(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                timeZoneId = prefs.timeZoneId,
                method = prefs.calcMethod,
                asrSchool = prefs.asrSchool,
                use24Hour = prefs.use24Hour,
            )
            val logs = app.container.database.prayerLogDao().getDayOnce(dateKey)
            val completedCount = logs.count {
                it.statusCode == PrayerStatus.ON_TIME.code || it.statusCode == PrayerStatus.LATE.code
            }
            val nextEntry = times.firstOrNull { it.isNext } ?: times.first { it.prayer == PrayerName.FAJR }

            val openIntent = Intent(context, MainActivity::class.java)
            val openPending = PendingIntent.getActivity(
                context,
                777,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            for (id in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_salah).apply {
                    setOnClickPendingIntent(R.id.widget_root, openPending)
                    setTextViewText(R.id.widget_next_prayer, "${nextEntry.prayer.displayName} • ${nextEntry.formattedTime}")
                    setTextViewText(R.id.widget_city, prefs.cityName)
                    setTextViewText(R.id.widget_progress, "$completedCount/5 logged")

                    val map = listOf(
                        Triple(PrayerName.FAJR, R.id.widget_col_fajr, R.id.widget_time_fajr),
                        Triple(PrayerName.DHUHR, R.id.widget_col_dhuhr, R.id.widget_time_dhuhr),
                        Triple(PrayerName.ASR, R.id.widget_col_asr, R.id.widget_time_asr),
                        Triple(PrayerName.MAGHRIB, R.id.widget_col_maghrib, R.id.widget_time_maghrib),
                        Triple(PrayerName.ISHA, R.id.widget_col_isha, R.id.widget_time_isha),
                    )
                    for ((prayer, colId, timeId) in map) {
                        val entry = times.firstOrNull { it.prayer == prayer } ?: continue
                        val shortTime = entry.formattedTime.replace(" AM", "").replace(" PM", "")
                        setTextViewText(timeId, shortTime)
                        if (entry.prayer == nextEntry.prayer) {
                            setInt(colId, "setBackgroundResource", R.drawable.widget_pill_active)
                        } else {
                            setInt(colId, "setBackgroundResource", 0)
                        }
                    }
                }
                manager.updateAppWidget(id, views)
            }
        }
    }
}
