package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthCheckInDao {

  @Query("SELECT * FROM health_checkin_logs ORDER BY recorded_at DESC, id DESC")
  fun getAllCheckIns(): Flow<List<HealthCheckInEntity>>

  @Query("SELECT * FROM health_checkin_logs WHERE id = :id LIMIT 1")
  fun getCheckInById(id: Long): Flow<HealthCheckInEntity?>

  @Query("SELECT * FROM health_checkin_logs WHERE LOWER(parent_name) = LOWER(:parentName) ORDER BY recorded_at DESC, id DESC")
  fun getCheckInsForParent(parentName: String): Flow<List<HealthCheckInEntity>>

  @Query("SELECT * FROM health_checkin_logs WHERE LOWER(parent_name) = LOWER(:parentName) ORDER BY recorded_at DESC, id DESC LIMIT 1")
  fun getLatestCheckInForParent(parentName: String): Flow<HealthCheckInEntity?>

  @Query("SELECT * FROM health_checkin_logs WHERE status_option = :statusOption ORDER BY recorded_at DESC, id DESC")
  fun getCheckInsByStatus(statusOption: String): Flow<List<HealthCheckInEntity>>

  @Query("SELECT * FROM health_checkin_logs ORDER BY recorded_at DESC, id DESC")
  suspend fun getAllCheckInsOnce(): List<HealthCheckInEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCheckIn(checkIn: HealthCheckInEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(checkIns: List<HealthCheckInEntity>)

  @Update
  suspend fun updateCheckIn(checkIn: HealthCheckInEntity)

  @Query("UPDATE health_checkin_logs SET synced_to_cloud = 1 WHERE id = :id")
  suspend fun markSynced(id: Long)

  @Delete
  suspend fun deleteCheckIn(checkIn: HealthCheckInEntity)

  @Query("DELETE FROM health_checkin_logs WHERE id = :id")
  suspend fun deleteCheckInById(id: Long)

  @Query("DELETE FROM health_checkin_logs")
  suspend fun deleteAllCheckIns()
}
