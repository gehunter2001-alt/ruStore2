package com.rustore.spokoynyvyhod.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val iconKey: String,
    val isDefault: Boolean,
    val isEnabled: Boolean = true,
    val isCompleted: Boolean = false,
    val sortOrder: Int,
    val isPinned: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "completion_history")
data class CompletionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val localDate: String,
    val completedCount: Int,
    val totalCount: Int,
    val completedAt: Long
)

@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey val key: String,
    val value: String
)
