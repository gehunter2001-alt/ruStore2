package com.rustore.spokoynyvyhod.data.repository

import com.rustore.spokoynyvyhod.data.local.AppMetaEntity
import com.rustore.spokoynyvyhod.data.local.CompletionHistoryEntity
import com.rustore.spokoynyvyhod.data.local.HistoryDao
import com.rustore.spokoynyvyhod.data.local.MetaDao
import com.rustore.spokoynyvyhod.data.local.TaskDao
import com.rustore.spokoynyvyhod.data.local.TaskEntity
import com.rustore.spokoynyvyhod.domain.HistoryItem
import com.rustore.spokoynyvyhod.domain.TaskItem
import com.rustore.spokoynyvyhod.util.DefaultTasks
import com.rustore.spokoynyvyhod.worker.ResetPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId

class TaskRepository(
    private val taskDao: TaskDao,
    private val historyDao: HistoryDao,
    private val metaDao: MetaDao,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    companion object {
        const val LAST_RESET_DATE_KEY = "last_reset_date"
    }

    fun observeTasks(): Flow<List<TaskItem>> = taskDao.observeTasks().map { entities -> entities.map { it.toDomain() } }
    fun observeHistory(limit: Int = 30): Flow<List<HistoryItem>> = historyDao.observeHistory(limit).map { list ->
        list.map { HistoryItem(it.localDate, it.completedCount, it.totalCount) }
    }

    suspend fun ensureDefaults() {
        if (taskDao.getTasks().isEmpty()) {
            DefaultTasks.build(clock()).forEach { taskDao.insertTask(it) }
            metaDao.put(AppMetaEntity(LAST_RESET_DATE_KEY, LocalDate.now().toString()))
        }
    }

    suspend fun toggleCompleted(id: Long, completed: Boolean) {
        val now = clock()
        taskDao.getTasks().firstOrNull { it.id == id }?.let { taskDao.updateTask(it.copy(isCompleted = completed, updatedAt = now)) }
    }

    suspend fun updateTaskEnabled(id: Long, enabled: Boolean) {
        val now = clock()
        taskDao.getTasks().firstOrNull { it.id == id }?.let { taskDao.updateTask(it.copy(isEnabled = enabled, updatedAt = now)) }
    }

    suspend fun addCustomTask(title: String, iconKey: String) {
        val trimmed = title.trim().take(40)
        if (trimmed.isBlank()) return
        val maxOrder = taskDao.getTasks().maxOfOrNull { it.sortOrder } ?: 0
        taskDao.insertTask(TaskEntity(title = trimmed, iconKey = iconKey, isDefault = false, sortOrder = maxOrder + 1, createdAt = clock(), updatedAt = clock()))
    }

    suspend fun deleteCustomTask(id: Long) = taskDao.deleteCustomTask(id)

    suspend fun updateTitle(id: Long, newTitle: String) {
        val trimmed = newTitle.trim().take(40)
        if (trimmed.isBlank()) return
        val now = clock()
        taskDao.getTasks().firstOrNull { it.id == id && !it.isDefault }?.let { taskDao.updateTask(it.copy(title = trimmed, updatedAt = now)) }
    }

    suspend fun reorder(taskId: Long, newOrder: Int) {
        val now = clock()
        val tasks = taskDao.getTasks().toMutableList()
        val index = tasks.indexOfFirst { it.id == taskId }
        if (index < 0) return
        val task = tasks.removeAt(index)
        val target = newOrder.coerceIn(0, tasks.size)
        tasks.add(target, task)
        tasks.forEachIndexed { idx, entity -> taskDao.updateTask(entity.copy(sortOrder = idx, updatedAt = now)) }
    }

    suspend fun setPinned(id: Long, pinned: Boolean) {
        val now = clock()
        taskDao.getTasks().firstOrNull { it.id == id }?.let { taskDao.updateTask(it.copy(isPinned = pinned, updatedAt = now)) }
    }

    suspend fun resetAllTasks() = taskDao.resetAll(clock())

    suspend fun checkAndResetIfNeeded(zoneId: ZoneId = ZoneId.systemDefault()) {
        val tasks = taskDao.getTasks()
        if (tasks.isEmpty()) return
        val lastReset = metaDao.getValue(LAST_RESET_DATE_KEY)
        val nowDate = LocalDate.now(zoneId).toString()
        if (ResetPolicy.shouldReset(lastReset, nowDate)) {
            resetAllTasks()
            metaDao.put(AppMetaEntity(LAST_RESET_DATE_KEY, nowDate))
        }
    }

    suspend fun markChecklistFinished() {
        val tasks = taskDao.getTasks().filter { it.isEnabled }
        val completed = tasks.count { it.isCompleted }
        historyDao.insert(
            CompletionHistoryEntity(
                localDate = LocalDate.now().toString(),
                completedCount = completed,
                totalCount = tasks.size,
                completedAt = clock()
            )
        )
        val olderThan = clock() - 30L * 24 * 60 * 60 * 1000
        historyDao.deleteOlderThan(olderThan)
    }

    private fun TaskEntity.toDomain(): TaskItem = TaskItem(id, title, iconKey, isDefault, isEnabled, isCompleted, sortOrder, isPinned)
}
