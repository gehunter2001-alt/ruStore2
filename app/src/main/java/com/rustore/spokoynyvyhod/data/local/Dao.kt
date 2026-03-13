package com.rustore.spokoynyvyhod.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isPinned DESC, sortOrder ASC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY isPinned DESC, sortOrder ASC")
    suspend fun getTasks(): List<TaskEntity>

    @Insert
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id AND isDefault = 0")
    suspend fun deleteCustomTask(id: Long)

    @Query("UPDATE tasks SET isCompleted = 0, updatedAt = :updatedAt")
    suspend fun resetAll(updatedAt: Long)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM completion_history ORDER BY completedAt DESC LIMIT :limit")
    fun observeHistory(limit: Int = 30): Flow<List<CompletionHistoryEntity>>

    @Insert
    suspend fun insert(entry: CompletionHistoryEntity)

    @Query("DELETE FROM completion_history WHERE completedAt < :olderThan")
    suspend fun deleteOlderThan(olderThan: Long)
}

@Dao
interface MetaDao {
    @Query("SELECT value FROM app_meta WHERE key = :key LIMIT 1")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(meta: AppMetaEntity)
}
