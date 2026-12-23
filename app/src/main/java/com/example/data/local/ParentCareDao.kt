package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Unified Room DAO interface providing full CRUD operations across all three
 * local offline tables: parental_tasks, appointments, and health_checkin_logs.
 */
@Dao
interface ParentCareDao {

  // =========================================================================
  // 1. Parental Tasks CRUD (`parental_tasks`)
  // =========================================================================

  @Query("SELECT * FROM parental_tasks ORDER BY created_at DESC")
  fun getAllParentalTasks(): Flow<List<ParentalTaskEntity>>

  @Query("SELECT * FROM parental_tasks WHERE id = :id LIMIT 1")
  fun getParentalTaskById(id: Long): Flow<ParentalTaskEntity?>

  @Query("SELECT * FROM parental_tasks WHERE status = :status ORDER BY created_at DESC")
  fun getParentalTasksByStatus(status: String): Flow<List<ParentalTaskEntity>>

  @Query("SELECT * FROM parental_tasks WHERE assigned_family_member = :assignedMember ORDER BY created_at DESC")
  fun getParentalTasksForMember(assignedMember: String): Flow<List<ParentalTaskEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertParentalTask(task: ParentalTaskEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertParentalTasks(tasks: List<ParentalTaskEntity>)

  @Update
  suspend fun updateParentalTask(task: ParentalTaskEntity)

  @Query("UPDATE parental_tasks SET status = :status WHERE id = :id")
  suspend fun updateParentalTaskStatus(id: Long, status: String)

  @Delete
  suspend fun deleteParentalTask(task: ParentalTaskEntity)

  @Query("DELETE FROM parental_tasks WHERE id = :id")
  suspend fun deleteParentalTaskById(id: Long)

  @Query("DELETE FROM parental_tasks")
  suspend fun deleteAllParentalTasks()

  // =========================================================================
  // 2. Appointments CRUD (`appointments`)
  // =========================================================================

  @Query("SELECT * FROM appointments ORDER BY created_at DESC")
  fun getAllAppointments(): Flow<List<AppointmentEntity>>

  @Query("SELECT * FROM appointments WHERE is_past = 0 ORDER BY created_at DESC")
  fun getUpcomingAppointments(): Flow<List<AppointmentEntity>>

  @Query("SELECT * FROM appointments WHERE is_past = 1 ORDER BY created_at DESC")
  fun getPastAppointments(): Flow<List<AppointmentEntity>>

  @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
  fun getAppointmentById(id: Long): Flow<AppointmentEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAppointment(appointment: AppointmentEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAppointments(appointments: List<AppointmentEntity>)

  @Update
  suspend fun updateAppointment(appointment: AppointmentEntity)

  @Query("UPDATE appointments SET is_past = :isPast WHERE id = :id")
  suspend fun updateAppointmentPastStatus(id: Long, isPast: Boolean)

  @Delete
  suspend fun deleteAppointment(appointment: AppointmentEntity)

  @Query("DELETE FROM appointments WHERE id = :id")
  suspend fun deleteAppointmentById(id: Long)

  @Query("DELETE FROM appointments")
  suspend fun deleteAllAppointments()

  // =========================================================================
  // 3. Health Check-in Logs CRUD (`health_checkin_logs`)
  // =========================================================================

  @Query("SELECT * FROM health_checkin_logs ORDER BY recorded_at DESC, id DESC")
  fun getAllHealthCheckIns(): Flow<List<HealthCheckInEntity>>

  @Query("SELECT * FROM health_checkin_logs WHERE id = :id LIMIT 1")
  fun getHealthCheckInById(id: Long): Flow<HealthCheckInEntity?>

  @Query("SELECT * FROM health_checkin_logs WHERE LOWER(parent_name) = LOWER(:parentName) ORDER BY recorded_at DESC, id DESC")
  fun getHealthCheckInsForParent(parentName: String): Flow<List<HealthCheckInEntity>>

  @Query("SELECT * FROM health_checkin_logs WHERE LOWER(parent_name) = LOWER(:parentName) ORDER BY recorded_at DESC, id DESC LIMIT 1")
  fun getLatestHealthCheckInForParent(parentName: String): Flow<HealthCheckInEntity?>

  @Query("SELECT * FROM health_checkin_logs WHERE status_option = :statusOption ORDER BY recorded_at DESC, id DESC")
  fun getHealthCheckInsByStatus(statusOption: String): Flow<List<HealthCheckInEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHealthCheckIn(checkIn: HealthCheckInEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHealthCheckIns(checkIns: List<HealthCheckInEntity>)

  @Update
  suspend fun updateHealthCheckIn(checkIn: HealthCheckInEntity)

  @Query("UPDATE health_checkin_logs SET synced_to_cloud = 1 WHERE id = :id")
  suspend fun markHealthCheckInSynced(id: Long)

  @Delete
  suspend fun deleteHealthCheckIn(checkIn: HealthCheckInEntity)

  @Query("DELETE FROM health_checkin_logs WHERE id = :id")
  suspend fun deleteHealthCheckInById(id: Long)

  @Query("DELETE FROM health_checkin_logs")
  suspend fun deleteAllHealthCheckIns()

  // =========================================================================
  // 4. Medications & Dose Logs Cleanup
  // =========================================================================

  @Query("DELETE FROM medications")
  suspend fun deleteAllMedications()

  @Query("DELETE FROM medication_logs")
  suspend fun deleteAllMedicationLogs()

  // =========================================================================
  // 5. Emergency Contacts & Parent Medical Profiles Cleanup
  // =========================================================================

  @Query("DELETE FROM parent_medical_profiles")
  suspend fun deleteAllParentMedicalProfiles()

  @Query("DELETE FROM emergency_contacts")
  suspend fun deleteAllEmergencyContacts()

  // =========================================================================
  // 6. Atomic Multi-Table Transaction Helpers
  // =========================================================================

  @Transaction
  suspend fun clearAllCareData() {
    deleteAllParentalTasks()
    deleteAllAppointments()
    deleteAllHealthCheckIns()
    deleteAllMedications()
    deleteAllMedicationLogs()
    deleteAllParentMedicalProfiles()
    deleteAllEmergencyContacts()
  }
}
