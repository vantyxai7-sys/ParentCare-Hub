package com.example.data

import android.content.Context
import com.example.data.local.HealthCheckInDao
import com.example.data.local.HealthCheckInEntity
import com.example.data.local.ParentCareDatabase
import com.example.model.CheckInOption
import com.example.model.HealthCheckInLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Repository bridging the Room health_checkin_logs table and the UI layer for offline check-in history.
 */
class HealthCheckInRepository(
  private val healthCheckInDao: HealthCheckInDao
) {

  val allCheckInLogs: Flow<List<HealthCheckInLog>> = healthCheckInDao.getAllCheckIns().map { entities ->
    entities.map { it.toHealthCheckInLog() }
  }

  fun logsForParent(parentName: String): Flow<List<HealthCheckInLog>> {
    return healthCheckInDao.getCheckInsForParent(parentName).map { entities ->
      entities.map { it.toHealthCheckInLog() }
    }
  }

  fun latestForParent(parentName: String): Flow<HealthCheckInLog?> {
    return healthCheckInDao.getLatestCheckInForParent(parentName).map { entity ->
      entity?.toHealthCheckInLog()
    }
  }

  suspend fun recordCheckIn(
    parentName: String,
    option: CheckInOption,
    notes: String = "",
    timestampDisplay: String = currentTimestampDisplay(),
    recordedAt: Long = System.currentTimeMillis()
  ): Long {
    val entity = HealthCheckInEntity(
      parentName = parentName.trim().ifBlank { "Parent" },
      statusOption = option.name,
      statusLabel = option.label,
      timestampDisplay = timestampDisplay,
      notes = notes.trim(),
      recordedAt = recordedAt,
      syncedToCloud = false
    )
    return healthCheckInDao.insertCheckIn(entity)
  }

  suspend fun updateCheckIn(
    id: Long,
    parentName: String,
    option: CheckInOption,
    notes: String,
    timestampDisplay: String,
    recordedAt: Long,
    syncedToCloud: Boolean = false
  ) {
    healthCheckInDao.updateCheckIn(
      HealthCheckInEntity(
        id = id,
        parentName = parentName.trim().ifBlank { "Parent" },
        statusOption = option.name,
        statusLabel = option.label,
        timestampDisplay = timestampDisplay,
        notes = notes.trim(),
        recordedAt = recordedAt,
        syncedToCloud = syncedToCloud
      )
    )
  }

  suspend fun markSynced(id: Long) {
    healthCheckInDao.markSynced(id)
  }

  suspend fun deleteCheckIn(logId: String) {
    val idLong = logId.toLongOrNull() ?: return
    healthCheckInDao.deleteCheckInById(idLong)
  }

  suspend fun deleteAllCheckIns() {
    healthCheckInDao.deleteAllCheckIns()
  }

  private fun currentTimestampDisplay(): String {
    val sdf = SimpleDateFormat("MMM d • h:mm a", Locale.getDefault())
    return sdf.format(Date())
  }

  companion object {
    @Volatile
    private var INSTANCE: HealthCheckInRepository? = null

    fun getInstance(context: Context): HealthCheckInRepository {
      return INSTANCE ?: synchronized(this) {
        val db = ParentCareDatabase.getInstance(context)
        val instance = HealthCheckInRepository(db.healthCheckInDao())
        INSTANCE = instance
        instance
      }
    }
  }
}

fun HealthCheckInEntity.toHealthCheckInLog(): HealthCheckInLog {
  val parsedOption = enumValues<CheckInOption>().firstOrNull {
    it.name.equals(statusOption, ignoreCase = true)
  } ?: CheckInOption.DOING_GOOD

  return HealthCheckInLog(
    id = id.toString(),
    parentName = parentName,
    option = parsedOption,
    timestampDisplay = timestampDisplay,
    notes = notes,
    recordedAtMillis = recordedAt
  )
}
