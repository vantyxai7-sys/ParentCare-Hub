package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ParentalTaskDao {

  @Query("SELECT * FROM parental_tasks ORDER BY created_at DESC")
  fun getAllTasks(): Flow<List<ParentalTaskEntity>>

  @Query("SELECT * FROM parental_tasks WHERE status = :status ORDER BY created_at DESC")
  fun getTasksByStatus(status: String): Flow<List<ParentalTaskEntity>>

  @Query("SELECT * FROM parental_tasks WHERE assigned_family_member = :assignedMember ORDER BY created_at DESC")
  fun getTasksForMember(assignedMember: String): Flow<List<ParentalTaskEntity>>

  @Query("SELECT * FROM parental_tasks WHERE id = :id LIMIT 1")
  fun getTaskById(id: Long): Flow<ParentalTaskEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTask(task: ParentalTaskEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(tasks: List<ParentalTaskEntity>)

  @Update
  suspend fun updateTask(task: ParentalTaskEntity)

  @Query("UPDATE parental_tasks SET status = :status WHERE id = :id")
  suspend fun updateTaskStatus(id: Long, status: String)

  @Query("SELECT * FROM parental_tasks ORDER BY created_at DESC")
  suspend fun getAllTasksOnce(): List<ParentalTaskEntity>

  @Query("SELECT * FROM parental_tasks WHERE remote_id = :remoteId LIMIT 1")
  suspend fun getTaskByRemoteId(remoteId: String): ParentalTaskEntity?

  @Query("SELECT * FROM parental_tasks WHERE remote_id = ''")
  suspend fun getUnsyncedTasks(): List<ParentalTaskEntity>

  @Query("UPDATE parental_tasks SET remote_id = :remoteId WHERE id = :id")
  suspend fun updateRemoteId(id: Long, remoteId: String)

  @Delete
  suspend fun deleteTask(task: ParentalTaskEntity)

  @Query("DELETE FROM parental_tasks WHERE id = :id")
  suspend fun deleteTaskById(id: Long)

  @Query("DELETE FROM parental_tasks WHERE remote_id = :remoteId")
  suspend fun deleteTaskByRemoteId(remoteId: String)

  @Query("DELETE FROM parental_tasks WHERE remote_id != ''")
  suspend fun deleteCloudSyncedTasks()

  @Query("DELETE FROM parental_tasks")
  suspend fun deleteAllTasks()
}
