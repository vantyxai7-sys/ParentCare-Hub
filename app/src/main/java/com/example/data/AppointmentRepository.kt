package com.example.data

import android.content.Context
import com.example.data.local.AppointmentDao
import com.example.data.local.AppointmentEntity
import com.example.data.local.ParentCareDatabase
import com.example.model.AppointmentType
import com.example.model.CareAppointment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository bridging the Room appointments table and the UI layer for offline-first access.
 */
class AppointmentRepository(
  private val appointmentDao: AppointmentDao
) {

  val allAppointments: Flow<List<CareAppointment>> = appointmentDao.getAllAppointments().map { entities ->
    entities.map { it.toCareAppointment() }
  }

  val upcomingAppointments: Flow<List<CareAppointment>> = appointmentDao.getUpcomingAppointments().map { entities ->
    entities.map { it.toCareAppointment() }
  }

  val pastAppointments: Flow<List<CareAppointment>> = appointmentDao.getPastAppointments().map { entities ->
    entities.map { it.toCareAppointment() }
  }

  suspend fun addAppointment(
    title: String,
    doctorOrClinic: String,
    dateTimeDisplay: String,
    location: String = "",
    type: AppointmentType = AppointmentType.DOCTOR,
    relatedParent: String = "Both",
    notes: String = ""
  ): Long {
    val entity = AppointmentEntity(
      title = title.trim(),
      doctorOrClinic = doctorOrClinic.trim(),
      dateTimeDisplay = dateTimeDisplay.trim(),
      location = location.trim(),
      appointmentType = type.name,
      relatedParent = relatedParent.trim().ifBlank { "Both" },
      notes = notes.trim(),
      isPast = false
    )
    return appointmentDao.insertAppointment(entity)
  }

  suspend fun toggleAppointmentPast(appointmentId: String) {
    val idLong = appointmentId.toLongOrNull() ?: return
    val existing = appointmentDao.getAppointmentByIdOnce(idLong) ?: return
    appointmentDao.updatePastStatus(idLong, !existing.isPast)
  }

  suspend fun deleteAppointment(appointmentId: String) {
    val idLong = appointmentId.toLongOrNull() ?: return
    appointmentDao.deleteAppointmentById(idLong)
  }

  suspend fun deleteAllAppointments() {
    appointmentDao.deleteAllAppointments()
  }

  suspend fun hasAnyAppointments(): Boolean {
    return appointmentDao.getAllAppointmentsOnce().isNotEmpty()
  }

  suspend fun importLegacyAppointments(legacyList: List<CareAppointment>) {
    if (legacyList.isEmpty()) return
    val entities = legacyList.map { appt ->
      AppointmentEntity(
        title = appt.title,
        doctorOrClinic = appt.doctorOrClinic,
        dateTimeDisplay = appt.dateTimeDisplay,
        location = appt.location,
        appointmentType = appt.appointmentType.name,
        relatedParent = appt.relatedParent.ifBlank { "Both" },
        notes = appt.notes,
        isPast = appt.isPast
      )
    }
    appointmentDao.insertAll(entities)
  }

  companion object {
    @Volatile
    private var INSTANCE: AppointmentRepository? = null

    fun getInstance(context: Context): AppointmentRepository {
      return INSTANCE ?: synchronized(this) {
        val db = ParentCareDatabase.getInstance(context)
        val instance = AppointmentRepository(db.appointmentDao())
        INSTANCE = instance
        instance
      }
    }
  }
}

fun AppointmentEntity.toCareAppointment(): CareAppointment {
  val parsedType = enumValues<AppointmentType>().firstOrNull {
    it.name.equals(appointmentType, ignoreCase = true)
  } ?: AppointmentType.DOCTOR

  return CareAppointment(
    id = id.toString(),
    title = title,
    doctorOrClinic = doctorOrClinic,
    dateTimeDisplay = dateTimeDisplay,
    location = location,
    appointmentType = parsedType,
    relatedParent = relatedParent,
    notes = notes,
    isPast = isPast
  )
}
