package com.rustore.spokoynyvyhod.di

import android.content.Context
import androidx.room.Room
import com.rustore.spokoynyvyhod.data.local.AppDatabase
import com.rustore.spokoynyvyhod.data.repository.TaskRepository
import com.rustore.spokoynyvyhod.data.repository.UserPreferencesStore
import com.rustore.spokoynyvyhod.rustore.RuStoreReviewManager
import com.rustore.spokoynyvyhod.rustore.RuStoreUpdateManager

object ServiceLocator {
    @Volatile private var db: AppDatabase? = null
    @Volatile private var repo: TaskRepository? = null

    fun repository(context: Context): TaskRepository = repo ?: synchronized(this) {
        repo ?: TaskRepository(database(context).taskDao(), database(context).historyDao(), database(context).metaDao()).also { repo = it }
    }

    fun prefs(context: Context) = UserPreferencesStore(context.applicationContext)

    fun updateManager(context: Context) = RuStoreUpdateManager(context.applicationContext)

    fun reviewManager(context: Context) = RuStoreReviewManager(context.applicationContext)

    private fun database(context: Context): AppDatabase = db ?: synchronized(this) {
        db ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "spokoyny_vyhod.db").build().also { db = it }
    }
}
