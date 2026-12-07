package com.example.data

import android.content.Context
import com.example.data.local.AppointmentEntity
import com.example.data.local.HealthCheckInEntity
import com.example.data.local.ParentCareDao
import com.example.data.local.ParentCareDatabase
import com.example.data.local.ParentalTaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * Unified local Room repository backed by [ParentCareDao], encapsulating
 * CRUD operations and atomic transactions across parental tasks, appointments,
 * and health check-in logs.
 */
class ParentCareLocalRepository(
  private val parentCareDao: ParentCareDao
) {

  // --- Parental Tasks ---
  val allParentalTasks: Flow<List<ParentalTaskEntity>> = parentCareDao.getAllParentalTasks()

  fun parentalTaskById(id: Long): Flow<ParentalTaskEntity?> = parentCareDao.getParentalTaskById(id)

  suspend fun upsertParentalTask(task: ParentalTaskEntity): Long = parentCareDao.insertParentalTask(task)

  suspend fun updateParentalTask(task: ParentalTaskEntity) = parentCareDao.updateParentalTask(task)

  suspend fun updateParentalTaskStatus(id: Long, status: String) = parentCareDao.updateParentalTaskStatus(id, status)

  suspend fun deleteParentalTaskById(id: Long) = parentCareDao.deleteParentalTaskById(id)

  // --- Appointments ---
  val allAppointments: Flow<List<AppointmentEntity>> = parentCareDao.getAllAppointments()
  val upcomingAppointments: Flow<List<AppointmentEntity>> = parentCareDao.getUpcomingAppointments()
  val pastAppointments: Flow<List<AppointmentEntity>> = parentCareDao.getPastAppointments()

  fun appointmentById(id: Long): Flow<AppointmentEntity?> = parentCareDao.getAppointmentById(id)

  suspend fun upsertAppointment(appointment: AppointmentEntity): Long = parentCareDao.insertAppointment(appointment)

  suspend fun updateAppointment(appointment: AppointmentEntity) = parentCareDao.updateAppointment(appointment)

  suspend fun updateAppointmentPastStatus(id: Long, isPast: Boolean) = parentCareDao.updateAppointmentPastStatus(id, isPast)

  suspend fun deleteAppointmentById(id: Long) = parentCareDao.deleteAppointmentById(id)

  // --- Health Check-in Logs ---
  val allHealthCheckIns: Flow<List<HealthCheckInEntity>> = parentCareDao.getAllHealthCheckIns()

  fun healthCheckInById(id: Long): Flow<HealthCheckInEntity?> = parentCareDao.getHealthCheckInById(id)

  fun healthCheckInsForParent(parentName: String): Flow<List<HealthCheckInEntity>> =
    parentCareDao.getHealthCheckInsForParent(parentName)

  fun latestHealthCheckInForParent(parentName: String): Flow<HealthCheckInEntity?> =
    parentCareDao.getLatestHealthCheckInForParent(parentName)

  suspend fun upsertHealthCheckIn(checkIn: HealthCheckInEntity): Long = parentCareDao.insertHealthCheckIn(checkIn)

  suspend fun updateHealthCheckIn(checkIn: HealthCheckInEntity) = parentCareDao.updateHealthCheckIn(checkIn)

  suspend fun deleteHealthCheckInById(id: Long) = parentCareDao.deleteHealthCheckInById(id)

  // --- Atomic Multi-Table Operations ---
  suspend fun clearAllLocalCareData() = parentCareDao.clearAllCareData()

  companion object {
    @Volatile
    private var INSTANCE: ParentCareLocalRepository? = null

    fun getInstance(context: Context): ParentCareLocalRepository {
      return INSTANCE ?: synchronized(this) {
        val db = ParentCareDatabase.getInstance(context)
        val instance = ParentCareLocalRepository(db.parentCareDao())
        INSTANCE = instance
        instance
      }
    }
  }
}
