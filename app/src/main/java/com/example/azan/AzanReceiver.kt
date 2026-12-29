package com.example.azan

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.NoorSalahApp
import com.example.R
import com.example.sound.RetroSoundEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AzanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(AzanScheduler.EXTRA_PRAYER_NAME) ?: "Prayer"
        val timeLabel = intent.getStringExtra(AzanScheduler.EXTRA_TIME_LABEL) ?: ""
        val city = intent.getStringExtra(AzanScheduler.EXTRA_CITY) ?: "your location"
        val style = intent.getStringExtra(AzanScheduler.EXTRA_SOUND_STYLE) ?: "melodic"

        showAzanNotification(context, prayerName, timeLabel, city, style)

        // Reschedule next day's alarms cleanly
        val app = context.applicationContext as? NoorSalahApp ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = app.container.preferencesRepository.getSnapshot()
                AzanScheduler.scheduleAll(context, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun showAzanNotification(
            context: Context,
            prayerName: String,
            timeLabel: String,
            city: String,
            soundStyle: String,
            soundEngine: RetroSoundEngine? = null,
        ) {
            AzanScheduler.ensureChannel(context)
            val hasPerm = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED

            if (soundStyle != "silent") {
                (soundEngine ?: RetroSoundEngine(context.applicationContext)).playAzanChime(soundStyle)
            }

            if (!hasPerm) return

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                900,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val notification = NotificationCompat.Builder(context, AzanScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(context.getString(R.string.azan_notification_title, prayerName))
                .setContentText(
                    context.getString(R.string.azan_notification_body, prayerName, timeLabel, city),
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(openPending)
                .build()

            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            manager.notify(prayerName.hashCode(), notification)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as? NoorSalahApp ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = app.container.preferencesRepository.getSnapshot()
                AzanScheduler.scheduleAll(context, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
