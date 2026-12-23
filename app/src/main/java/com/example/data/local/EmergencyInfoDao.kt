package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for offline-first emergency contacts and per-parent medical info cards.
 */
@Dao
interface EmergencyInfoDao {

  // --- Parent Medical Info Cards ---

  @Query("SELECT * FROM parent_medical_profiles ORDER BY parent_name ASC")
  fun getAllMedicalProfiles(): Flow<List<ParentMedicalProfileEntity>>

  @Query("SELECT * FROM parent_medical_profiles WHERE LOWER(parent_name) = LOWER(:parentName) LIMIT 1")
  fun getMedicalProfileForParent(parentName: String): Flow<ParentMedicalProfileEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMedicalProfile(profile: ParentMedicalProfileEntity)

  @Query("DELETE FROM parent_medical_profiles WHERE LOWER(parent_name) = LOWER(:parentName)")
  suspend fun deleteMedicalProfile(parentName: String)

  @Query("DELETE FROM parent_medical_profiles")
  suspend fun deleteAllMedicalProfiles()

  // --- Emergency Contacts ---

  @Query("SELECT * FROM emergency_contacts ORDER BY is_primary DESC, name ASC")
  fun getAllEmergencyContacts(): Flow<List<EmergencyContactEntity>>

  @Query(
    "SELECT * FROM emergency_contacts WHERE LOWER(related_parent) = LOWER(:parentName) OR LOWER(related_parent) = 'both' ORDER BY is_primary DESC, name ASC"
  )
  fun getEmergencyContactsForParent(parentName: String): Flow<List<EmergencyContactEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEmergencyContact(contact: EmergencyContactEntity): Long

  @Update
  suspend fun updateEmergencyContact(contact: EmergencyContactEntity)

  @Query("UPDATE emergency_contacts SET is_primary = :isPrimary WHERE id = :id")
  suspend fun updatePrimaryFlag(id: Long, isPrimary: Boolean)

  @Query("DELETE FROM emergency_contacts WHERE id = :id")
  suspend fun deleteEmergencyContactById(id: Long)

  @Query("DELETE FROM emergency_contacts")
  suspend fun deleteAllEmergencyContacts()
}
