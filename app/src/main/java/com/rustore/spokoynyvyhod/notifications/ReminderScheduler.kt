package com.rustore.spokoynyvyhod.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.rustore.spokoynyvyhod.MainActivity
import com.rustore.spokoynyvyhod.domain.ReminderSettings
import com.rustore.spokoynyvyhod.worker.DailyResetWorker
import java.time.Duration
import java.time.LocalDateTime
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val CHANNEL_ID = "daily_reminder"
    private const val REMINDER_REQ = 103

    fun scheduleDailyReset(context: Context) {
        val request = PeriodicWorkRequestBuilder<DailyResetWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(Duration.ofMinutes(15))
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("daily_reset", ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun scheduleReminder(context: Context, settings: ReminderSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = reminderPendingIntent(context)
        alarmManager.cancel(pi)
        if (!settings.enabled) return

        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, settings.hour)
            set(Calendar.MINUTE, settings.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) add(Calendar.DAY_OF_MONTH, 1)
        }
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
    }

    fun restoreReminder(context: Context) {
        // Напоминание пересоздаётся при следующем запуске на основе DataStore.
        scheduleDailyReset(context)
    }

    fun createChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Ежедневные напоминания", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
    }

    fun channelId() = CHANNEL_ID

    fun reminderPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
        return PendingIntent.getBroadcast(context, REMINDER_REQ, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun quickCheckIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).putExtra("open_quick_check", true)
        return PendingIntent.getActivity(context, 104, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}
