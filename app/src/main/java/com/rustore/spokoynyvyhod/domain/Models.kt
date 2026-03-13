package com.rustore.spokoynyvyhod.domain

data class TaskItem(
    val id: Long,
    val title: String,
    val iconKey: String,
    val isDefault: Boolean,
    val isEnabled: Boolean,
    val isCompleted: Boolean,
    val sortOrder: Int,
    val isPinned: Boolean
)

data class HistoryItem(
    val date: String,
    val completedCount: Int,
    val totalCount: Int
)

enum class AppTheme { SYSTEM, LIGHT, DARK }

data class ReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 8,
    val minute: Int = 0,
    val beforeExitReminder: Boolean = false
)
