package com.example.data

import android.content.Context
import com.example.data.local.MedicationDao
import com.example.data.local.MedicationEntity
import com.example.data.local.MedicationLogEntity
import com.example.data.local.ParentCareDatabase
import com.example.model.Medication
import com.example.model.MedicationDoseStatus
import com.example.model.MedicationFrequency
import com.example.model.MedicationLog
import com.example.model.MedicationTimeSlot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Repository bridging the Room medications and medication_logs tables with the UI layer.
 */
class MedicationRepository(
  private val medicationDao: MedicationDao
) {

  val allMedications: Flow<List<Medication>> = medicationDao.getAllMedications().map { list ->
    list.map { it.toMedication() }
  }

  val activeMedications: Flow<List<Medication>> = medicationDao.getActiveMedications().map { list ->
    list.map { it.toMedication() }
  }

  val allLogs: Flow<List<MedicationLog>> = medicationDao.getAllLogs().map { list ->
    list.map { it.toMedicationLog() }
  }

  fun logsForDate(dateKey: String): Flow<List<MedicationLog>> =
    medicationDao.getLogsForDate(dateKey).map { list ->
      list.map { it.toMedicationLog() }
    }

  suspend fun getActiveReminderMedicationsOnce(): List<Medication> =
    medicationDao.getActiveReminderMedicationsOnce().map { it.toMedication() }

  suspend fun getMedicationById(id: String): Medication? {
    val idLong = id.toLongOrNull() ?: return null
    return medicationDao.getMedicationByIdOnce(idLong)?.toMedication()
  }

  suspend fun addMedication(
    name: String,
    dosage: String,
    relatedParent: String,
    frequency: MedicationFrequency,
    timeSlot: MedicationTimeSlot,
    hour: Int,
    minute: Int,
    reminderEnabled: Boolean,
    instructions: String = "",
    prescribedBy: String = "",
    stockRemaining: Int? = null
  ): Medication {
    val cleanName = name.trim()
    val cleanDosage = dosage.trim()
    val cleanParent = normalizeParent(relatedParent)
    val shouldRemind = reminderEnabled && frequency != MedicationFrequency.AS_NEEDED
    val entity = MedicationEntity(
      name = cleanName,
      dosage = cleanDosage,
      relatedParent = cleanParent,
      frequency = frequency.name,
      timeSlot = timeSlot.name,
      hour = hour.coerceIn(0, 23),
      minute = minute.coerceIn(0, 59),
      reminderEnabled = shouldRemind,
      instructions = instructions.trim(),
      prescribedBy = prescribedBy.trim(),
      stockRemaining = stockRemaining?.coerceAtLeast(0),
      isActive = true
    )
    val insertedId = medicationDao.insertMedication(entity)
    return entity.copy(id = insertedId).toMedication()
  }

  suspend fun updateMedication(medication: Medication): Medication? {
    val idLong = medication.id.toLongOrNull() ?: return null
    val shouldRemind = medication.reminderEnabled && medication.frequency != MedicationFrequency.AS_NEEDED
    val updatedEntity = MedicationEntity(
      id = idLong,
      name = medication.name.trim(),
      dosage = medication.dosage.trim(),
      relatedParent = normalizeParent(medication.relatedParent),
      frequency = medication.frequency.name,
      timeSlot = medication.timeSlot.name,
      hour = medication.hour.coerceIn(0, 23),
      minute = medication.minute.coerceIn(0, 59),
      reminderEnabled = shouldRemind,
      instructions = medication.instructions.trim(),
      prescribedBy = medication.prescribedBy.trim(),
      stockRemaining = medication.stockRemaining?.coerceAtLeast(0),
      isActive = medication.isActive,
      createdAt = medication.createdAt
    )
    medicationDao.updateMedication(updatedEntity)
    return updatedEntity.toMedication()
  }

  suspend fun toggleReminder(medicationId: String, enabled: Boolean): Medication? {
    val idLong = medicationId.toLongOrNull() ?: return null
    val existing = medicationDao.getMedicationByIdOnce(idLong) ?: return null
    val effectiveEnabled = enabled && existing.frequency != MedicationFrequency.AS_NEEDED.name
    medicationDao.updateReminderEnabled(idLong, effectiveEnabled)
    return existing.copy(reminderEnabled = effectiveEnabled).toMedication()
  }

  suspend fun deleteMedication(medicationId: String) {
    val idLong = medicationId.toLongOrNull() ?: return
    medicationDao.deleteLogsForMedication(idLong)
    medicationDao.deleteMedicationById(idLong)
  }

  suspend fun recordDose(
    medication: Medication,
    parentName: String,
    status: MedicationDoseStatus,
    dateKey: String = currentDateKey(),
    notes: String = "",
    timestampDisplay: String = currentTimestampDisplay(),
    recordedAtMillis: Long = System.currentTimeMillis()
  ): MedicationLog? {
    val medIdLong = medication.id.toLongOrNull() ?: return null
    val cleanParent = if (parentName.equals("Both", ignoreCase = true)) "Mom" else parentName.trim()
    val existingLog = medicationDao.getLogForMedicationOnDate(medIdLong, dateKey, cleanParent)
    val latestMed = medicationDao.getMedicationByIdOnce(medIdLong)

    // Keep stock count accurate when transitioning between no log / SKIPPED / TAKEN
    if (latestMed != null && latestMed.stockRemaining != null) {
      val wasTaken = existingLog?.status == MedicationDoseStatus.TAKEN.name
      val nowTaken = status == MedicationDoseStatus.TAKEN
      when {
        !wasTaken && nowTaken -> {
          medicationDao.updateStockRemaining(medIdLong, (latestMed.stockRemaining - 1).coerceAtLeast(0))
        }
        wasTaken && !nowTaken -> {
          medicationDao.updateStockRemaining(medIdLong, latestMed.stockRemaining + 1)
        }
      }
    }

    val entity = MedicationLogEntity(
      id = existingLog?.id ?: 0,
      medicationId = medIdLong,
      medicationName = medication.name,
      dosage = medication.dosage,
      parentName = cleanParent,
      dateKey = dateKey,
      status = status.name,
      takenAt = recordedAtMillis,
      timestampDisplay = timestampDisplay,
      notes = notes.trim()
    )
    val logId = medicationDao.insertLog(entity)
    return entity.copy(id = logId).toMedicationLog()
  }

  suspend fun undoDose(
    medicationId: String,
    parentName: String,
    dateKey: String = currentDateKey()
  ) {
    val medIdLong = medicationId.toLongOrNull() ?: return
    val existingLog = medicationDao.getLogForMedicationOnDate(medIdLong, dateKey, parentName.trim()) ?: return
    if (existingLog.status == MedicationDoseStatus.TAKEN.name) {
      val latestMed = medicationDao.getMedicationByIdOnce(medIdLong)
      if (latestMed != null && latestMed.stockRemaining != null) {
        medicationDao.updateStockRemaining(medIdLong, latestMed.stockRemaining + 1)
      }
    }
    medicationDao.deleteLogById(existingLog.id)
  }

  suspend fun deleteAll() {
    medicationDao.deleteAllLogs()
    medicationDao.deleteAllMedications()
  }

  private fun normalizeParent(raw: String): String = when {
    raw.equals("Dad", ignoreCase = true) -> "Dad"
    raw.equals("Both", ignoreCase = true) -> "Both"
    else -> "Mom"
  }

  companion object {
    @Volatile
    private var INSTANCE: MedicationRepository? = null

    fun currentDateKey(date: Date = Date()): String {
      return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
    }

    fun currentTimestampDisplay(date: Date = Date()): String {
      return SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(date)
    }

    fun getInstance(context: Context): MedicationRepository {
      return INSTANCE ?: synchronized(this) {
        val db = ParentCareDatabase.getInstance(context)
        val instance = MedicationRepository(db.medicationDao())
        INSTANCE = instance
        instance
      }
    }
  }
}

fun MedicationEntity.toMedication(): Medication {
  val parsedFreq = enumValues<MedicationFrequency>().firstOrNull {
    it.name.equals(frequency, ignoreCase = true)
  } ?: MedicationFrequency.DAILY
  val parsedSlot = enumValues<MedicationTimeSlot>().firstOrNull {
    it.name.equals(timeSlot, ignoreCase = true)
  } ?: MedicationTimeSlot.MORNING

  return Medication(
    id = id.toString(),
    name = name,
    dosage = dosage,
    relatedParent = relatedParent,
    frequency = parsedFreq,
    timeSlot = parsedSlot,
    hour = hour,
    minute = minute,
    reminderEnabled = reminderEnabled,
    instructions = instructions,
    prescribedBy = prescribedBy,
    stockRemaining = stockRemaining,
    isActive = isActive,
    createdAt = createdAt
  )
}

fun MedicationLogEntity.toMedicationLog(): MedicationLog {
  val parsedStatus = enumValues<MedicationDoseStatus>().firstOrNull {
    it.name.equals(status, ignoreCase = true)
  } ?: MedicationDoseStatus.TAKEN

  return MedicationLog(
    id = id.toString(),
    medicationId = medicationId.toString(),
    medicationName = medicationName,
    dosage = dosage,
    parentName = parentName,
    dateKey = dateKey,
    status = parsedStatus,
    takenAtMillis = takenAt,
    timestampDisplay = timestampDisplay,
    notes = notes
  )
}
