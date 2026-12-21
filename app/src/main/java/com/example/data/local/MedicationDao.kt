package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for offline-first medication schedules and daily intake logs.
 */
@Dao
interface MedicationDao {

  @Query("SELECT * FROM medications ORDER BY is_active DESC, hour ASC, minute ASC, name ASC")
  fun getAllMedications(): Flow<List<MedicationEntity>>

  @Query("SELECT * FROM medications WHERE is_active = 1 ORDER BY hour ASC, minute ASC, name ASC")
  fun getActiveMedications(): Flow<List<MedicationEntity>>

  @Query("SELECT * FROM medications WHERE is_active = 1 AND reminder_enabled = 1")
  suspend fun getActiveReminderMedicationsOnce(): List<MedicationEntity>

  @Query("SELECT * FROM medications WHERE id = :id LIMIT 1")
  suspend fun getMedicationByIdOnce(id: Long): MedicationEntity?

  @Query(
    "SELECT * FROM medications WHERE LOWER(related_parent) = LOWER(:parentName) OR LOWER(related_parent) = 'both' ORDER BY is_active DESC, hour ASC, minute ASC"
  )
  fun getMedicationsForParent(parentName: String): Flow<List<MedicationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMedication(medication: MedicationEntity): Long

  @Update
  suspend fun updateMedication(medication: MedicationEntity)

  @Query("UPDATE medications SET reminder_enabled = :enabled WHERE id = :id")
  suspend fun updateReminderEnabled(id: Long, enabled: Boolean)

  @Query("UPDATE medications SET stock_remaining = :stock WHERE id = :id")
  suspend fun updateStockRemaining(id: Long, stock: Int?)

  @Query("DELETE FROM medications WHERE id = :id")
  suspend fun deleteMedicationById(id: Long)

  @Query("DELETE FROM medications")
  suspend fun deleteAllMedications()

  // --- Intake Logs ---

  @Query("SELECT * FROM medication_logs ORDER BY taken_at DESC, id DESC")
  fun getAllLogs(): Flow<List<MedicationLogEntity>>

  @Query("SELECT * FROM medication_logs WHERE date_key = :dateKey ORDER BY taken_at DESC, id DESC")
  fun getLogsForDate(dateKey: String): Flow<List<MedicationLogEntity>>

  @Query("SELECT * FROM medication_logs WHERE LOWER(parent_name) = LOWER(:parentName) ORDER BY taken_at DESC, id DESC")
  fun getLogsForParent(parentName: String): Flow<List<MedicationLogEntity>>

  @Query(
    "SELECT * FROM medication_logs WHERE medication_id = :medicationId AND date_key = :dateKey AND LOWER(parent_name) = LOWER(:parentName) LIMIT 1"
  )
  suspend fun getLogForMedicationOnDate(
    medicationId: Long,
    dateKey: String,
    parentName: String
  ): MedicationLogEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: MedicationLogEntity): Long

  @Query("DELETE FROM medication_logs WHERE id = :id")
  suspend fun deleteLogById(id: Long)

  @Query("DELETE FROM medication_logs WHERE medication_id = :medicationId")
  suspend fun deleteLogsForMedication(medicationId: Long)

  @Query("DELETE FROM medication_logs")
  suspend fun deleteAllLogs()
}
