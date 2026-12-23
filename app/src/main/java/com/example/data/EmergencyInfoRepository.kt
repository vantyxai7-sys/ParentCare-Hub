package com.example.data

import android.content.Context
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.EmergencyInfoDao
import com.example.data.local.ParentCareDatabase
import com.example.data.local.ParentMedicalProfileEntity
import com.example.model.EmergencyContact
import com.example.model.EmergencyContactRole
import com.example.model.ParentMedicalProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Repository bridging Room emergency contacts and parent medical info cards with the UI layer.
 */
class EmergencyInfoRepository(
  private val emergencyInfoDao: EmergencyInfoDao
) {

  val allMedicalProfiles: Flow<List<ParentMedicalProfile>> =
    emergencyInfoDao.getAllMedicalProfiles().map { list ->
      list.map { it.toParentMedicalProfile() }
    }

  val allEmergencyContacts: Flow<List<EmergencyContact>> =
    emergencyInfoDao.getAllEmergencyContacts().map { list ->
      list.map { it.toEmergencyContact() }
    }

  fun medicalProfileForParent(parentName: String): Flow<ParentMedicalProfile?> =
    emergencyInfoDao.getMedicalProfileForParent(parentName).map { it?.toParentMedicalProfile() }

  fun emergencyContactsForParent(parentName: String): Flow<List<EmergencyContact>> =
    emergencyInfoDao.getEmergencyContactsForParent(parentName).map { list ->
      list.map { it.toEmergencyContact() }
    }

  suspend fun saveMedicalProfile(profile: ParentMedicalProfile): ParentMedicalProfile {
    val cleanParent = normalizeParentName(profile.parentName)
    val now = System.currentTimeMillis()
    val timestamp = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(now))
    val entity = ParentMedicalProfileEntity(
      parentName = cleanParent,
      fullName = profile.fullName.trim(),
      dateOfBirth = profile.dateOfBirth.trim(),
      bloodType = profile.bloodType.trim().ifBlank { "Unknown" },
      allergies = profile.allergies.trim(),
      conditions = profile.conditions.trim(),
      insuranceProvider = profile.insuranceProvider.trim(),
      insurancePolicyId = profile.insurancePolicyId.trim(),
      preferredHospital = profile.preferredHospital.trim(),
      primaryDoctorName = profile.primaryDoctorName.trim(),
      primaryDoctorPhone = profile.primaryDoctorPhone.trim(),
      pharmacyName = profile.pharmacyName.trim(),
      pharmacyPhone = profile.pharmacyPhone.trim(),
      emergencyNotes = profile.emergencyNotes.trim(),
      updatedAt = now,
      updatedAtDisplay = timestamp
    )
    emergencyInfoDao.upsertMedicalProfile(entity)
    return entity.toParentMedicalProfile()
  }

  suspend fun addEmergencyContact(
    name: String,
    relationship: String,
    phone: String,
    role: EmergencyContactRole,
    relatedParent: String,
    isPrimary: Boolean,
    notes: String = ""
  ): EmergencyContact {
    val entity = EmergencyContactEntity(
      name = name.trim(),
      relationship = relationship.trim(),
      phone = phone.trim(),
      role = role.name,
      relatedParent = normalizeTargetParent(relatedParent),
      isPrimary = isPrimary,
      notes = notes.trim()
    )
    val id = emergencyInfoDao.insertEmergencyContact(entity)
    return entity.copy(id = id).toEmergencyContact()
  }

  suspend fun updateEmergencyContact(contact: EmergencyContact): EmergencyContact? {
    val idLong = contact.id.toLongOrNull() ?: return null
    val entity = EmergencyContactEntity(
      id = idLong,
      name = contact.name.trim(),
      relationship = contact.relationship.trim(),
      phone = contact.phone.trim(),
      role = contact.role.name,
      relatedParent = normalizeTargetParent(contact.relatedParent),
      isPrimary = contact.isPrimary,
      notes = contact.notes.trim(),
      createdAt = contact.createdAt
    )
    emergencyInfoDao.updateEmergencyContact(entity)
    return entity.toEmergencyContact()
  }

  suspend fun togglePrimaryContact(contactId: String, isPrimary: Boolean) {
    val idLong = contactId.toLongOrNull() ?: return
    emergencyInfoDao.updatePrimaryFlag(idLong, isPrimary)
  }

  suspend fun deleteEmergencyContact(contactId: String) {
    val idLong = contactId.toLongOrNull() ?: return
    emergencyInfoDao.deleteEmergencyContactById(idLong)
  }

  suspend fun deleteAll() {
    emergencyInfoDao.deleteAllEmergencyContacts()
    emergencyInfoDao.deleteAllMedicalProfiles()
  }

  private fun normalizeParentName(raw: String): String =
    if (raw.equals("Dad", ignoreCase = true)) "Dad" else "Mom"

  private fun normalizeTargetParent(raw: String): String = when {
    raw.equals("Mom", ignoreCase = true) -> "Mom"
    raw.equals("Dad", ignoreCase = true) -> "Dad"
    else -> "Both"
  }

  companion object {
    @Volatile
    private var INSTANCE: EmergencyInfoRepository? = null

    fun getInstance(context: Context): EmergencyInfoRepository {
      return INSTANCE ?: synchronized(this) {
        val db = ParentCareDatabase.getInstance(context)
        val instance = EmergencyInfoRepository(db.emergencyInfoDao())
        INSTANCE = instance
        instance
      }
    }
  }
}

fun ParentMedicalProfileEntity.toParentMedicalProfile(): ParentMedicalProfile =
  ParentMedicalProfile(
    parentName = parentName,
    fullName = fullName,
    dateOfBirth = dateOfBirth,
    bloodType = bloodType,
    allergies = allergies,
    conditions = conditions,
    insuranceProvider = insuranceProvider,
    insurancePolicyId = insurancePolicyId,
    preferredHospital = preferredHospital,
    primaryDoctorName = primaryDoctorName,
    primaryDoctorPhone = primaryDoctorPhone,
    pharmacyName = pharmacyName,
    pharmacyPhone = pharmacyPhone,
    emergencyNotes = emergencyNotes,
    updatedAtMillis = updatedAt,
    updatedAtDisplay = updatedAtDisplay
  )

fun EmergencyContactEntity.toEmergencyContact(): EmergencyContact {
  val parsedRole = enumValues<EmergencyContactRole>().firstOrNull {
    it.name.equals(role, ignoreCase = true)
  } ?: EmergencyContactRole.FAMILY

  return EmergencyContact(
    id = id.toString(),
    name = name,
    relationship = relationship,
    phone = phone,
    role = parsedRole,
    relatedParent = relatedParent,
    isPrimary = isPrimary,
    notes = notes,
    createdAt = createdAt
  )
}
