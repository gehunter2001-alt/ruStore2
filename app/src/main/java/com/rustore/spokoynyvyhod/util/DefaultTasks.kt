package com.rustore.spokoynyvyhod.util

import com.rustore.spokoynyvyhod.data.local.TaskEntity

object DefaultTasks {
    fun build(now: Long): List<TaskEntity> = listOf(
        TaskEntity(title = "Выключить воду", iconKey = "water", isDefault = true, sortOrder = 0, createdAt = now, updatedAt = now),
        TaskEntity(title = "Выключить плиту", iconKey = "stove", isDefault = true, sortOrder = 1, createdAt = now, updatedAt = now),
        TaskEntity(title = "Выключить свет", iconKey = "light", isDefault = true, sortOrder = 2, createdAt = now, updatedAt = now),
        TaskEntity(title = "Выключить утюг", iconKey = "iron", isDefault = true, sortOrder = 3, createdAt = now, updatedAt = now),
        TaskEntity(title = "Закрыть дверь", iconKey = "door", isDefault = true, sortOrder = 4, createdAt = now, updatedAt = now),
        TaskEntity(title = "Закрыть окна", iconKey = "window", isDefault = true, sortOrder = 5, createdAt = now, updatedAt = now),
        TaskEntity(title = "Покормить питомца", iconKey = "pet", isDefault = true, sortOrder = 6, createdAt = now, updatedAt = now),
        TaskEntity(title = "Своё дело", iconKey = "custom", isDefault = true, sortOrder = 7, createdAt = now, updatedAt = now, isEnabled = false)
    )
}
