package com.rustore.spokoynyvyhod.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rustore.spokoynyvyhod.notifications.ReminderScheduler

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        ReminderScheduler.scheduleDailyReset(context)
        ReminderScheduler.restoreReminder(context)
    }
}
