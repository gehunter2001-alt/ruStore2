package com.rustore.spokoynyvyhod

import android.app.Application
import com.rustore.spokoynyvyhod.notifications.ReminderScheduler

class SpokoynyVyhodApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.scheduleDailyReset(this)
        ReminderScheduler.createChannel(this)
    }
}
