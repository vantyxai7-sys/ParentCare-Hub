package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

  @Query("SELECT * FROM appointments ORDER BY created_at DESC")
  fun getAllAppointments(): Flow<List<AppointmentEntity>>

  @Query("SELECT * FROM appointments WHERE is_past = 0 ORDER BY created_at DESC")
  fun getUpcomingAppointments(): Flow<List<AppointmentEntity>>

  @Query("SELECT * FROM appointments WHERE is_past = 1 ORDER BY created_at DESC")
  fun getPastAppointments(): Flow<List<AppointmentEntity>>

  @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
  fun getAppointmentById(id: Long): Flow<AppointmentEntity?>

  @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
  suspend fun getAppointmentByIdOnce(id: Long): AppointmentEntity?

  @Query("SELECT * FROM appointments ORDER BY created_at DESC")
  suspend fun getAllAppointmentsOnce(): List<AppointmentEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAppointment(appointment: AppointmentEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(appointments: List<AppointmentEntity>)

  @Update
  suspend fun updateAppointment(appointment: AppointmentEntity)

  @Query("UPDATE appointments SET is_past = :isPast WHERE id = :id")
  suspend fun updatePastStatus(id: Long, isPast: Boolean)

  @Delete
  suspend fun deleteAppointment(appointment: AppointmentEntity)

  @Query("DELETE FROM appointments WHERE id = :id")
  suspend fun deleteAppointmentById(id: Long)

  @Query("DELETE FROM appointments")
  suspend fun deleteAllAppointments()
}
