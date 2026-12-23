package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.EmergencyInfoRepository
import com.example.data.local.ParentCareDao
import com.example.data.local.ParentCareDatabase
import com.example.model.EmergencyContactRole
import com.example.model.ParentMedicalProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EmergencyInfoRoomTest {

  private lateinit var database: ParentCareDatabase
  private lateinit var parentCareDao: ParentCareDao
  private lateinit var emergencyInfoRepository: EmergencyInfoRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, ParentCareDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    parentCareDao = database.parentCareDao()
    emergencyInfoRepository = EmergencyInfoRepository(database.emergencyInfoDao())
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun medicalProfiles_storeAndUpdatePerParentIndependently() = runBlocking {
    val momSaved = emergencyInfoRepository.saveMedicalProfile(
      ParentMedicalProfile(
        parentName = "Mom",
        fullName = "Mary Johnson",
        bloodType = "O+",
        allergies = "Penicillin",
        conditions = "Hypertension",
        primaryDoctorName = "Dr. Patel",
        primaryDoctorPhone = "+1 555-0140"
      )
    )
    assertEquals("Mom", momSaved.parentName)
    assertTrue(momSaved.updatedAtDisplay.isNotBlank())
    assertTrue(momSaved.hasAnyInfo)

    emergencyInfoRepository.saveMedicalProfile(
      ParentMedicalProfile(
        parentName = "Dad",
        fullName = "Robert Johnson",
        bloodType = "A-",
        allergies = "Sulfa drugs"
      )
    )

    val momLoaded = emergencyInfoRepository.medicalProfileForParent("mom").first()
    val dadLoaded = emergencyInfoRepository.medicalProfileForParent("dad").first()
    assertEquals("O+", momLoaded?.bloodType)
    assertEquals("Penicillin", momLoaded?.allergies)
    assertEquals("A-", dadLoaded?.bloodType)
    assertEquals("Sulfa drugs", dadLoaded?.allergies)

    // Updating Mom keeps Dad intact
    emergencyInfoRepository.saveMedicalProfile(momLoaded!!.copy(preferredHospital = "City General"))
    assertEquals("City General", emergencyInfoRepository.medicalProfileForParent("Mom").first()?.preferredHospital)
    assertEquals("A-", emergencyInfoRepository.medicalProfileForParent("Dad").first()?.bloodType)
  }

  @Test
  fun emergencyContacts_filterByParentAndPinPrimaryFirst() = runBlocking {
    val momDoc = emergencyInfoRepository.addEmergencyContact(
      name = "Dr. Patel",
      relationship = "Primary Care",
      phone = "+1 555-0140",
      role = EmergencyContactRole.PRIMARY_CARE,
      relatedParent = "Mom",
      isPrimary = false
    )
    emergencyInfoRepository.addEmergencyContact(
      name = "Uncle Raj",
      relationship = "Neighbor",
      phone = "+1 555-0177",
      role = EmergencyContactRole.NEIGHBOR,
      relatedParent = "Both",
      isPrimary = true,
      notes = "Has spare key"
    )
    emergencyInfoRepository.addEmergencyContact(
      name = "Dr. Kim",
      relationship = "Cardiologist",
      phone = "+1 555-0199",
      role = EmergencyContactRole.SPECIALIST,
      relatedParent = "Dad",
      isPrimary = false
    )

    val momList = emergencyInfoRepository.emergencyContactsForParent("Mom").first()
    assertEquals(2, momList.size)
    assertEquals("Uncle Raj", momList.first().name)
    assertTrue(momList.first().isPrimary)

    val dadList = emergencyInfoRepository.emergencyContactsForParent("Dad").first()
    assertEquals(2, dadList.size)
    assertEquals("Uncle Raj", dadList.first().name)

    // Toggle primary flag and update phone
    emergencyInfoRepository.togglePrimaryContact(momDoc.id, true)
    val updatedDoc = momDoc.copy(phone = "+1 555-0141", isPrimary = true)
    emergencyInfoRepository.updateEmergencyContact(updatedDoc)

    val reloaded = emergencyInfoRepository.emergencyContactsForParent("Mom").first()
      .first { it.id == momDoc.id }
    assertTrue(reloaded.isPrimary)
    assertEquals("+1 555-0141", reloaded.phone)

    emergencyInfoRepository.deleteEmergencyContact(momDoc.id)
    assertEquals(1, emergencyInfoRepository.emergencyContactsForParent("Mom").first().size)
  }

  @Test
  fun clearAllCareData_clearsEmergencyContactsAndMedicalProfiles() = runBlocking {
    emergencyInfoRepository.saveMedicalProfile(
      ParentMedicalProfile(parentName = "Mom", bloodType = "B+", allergies = "Peanuts")
    )
    emergencyInfoRepository.addEmergencyContact(
      name = "Local Pharmacy",
      relationship = "Main St",
      phone = "+1 555-0188",
      role = EmergencyContactRole.PHARMACY,
      relatedParent = "Both",
      isPrimary = false
    )

    parentCareDao.clearAllCareData()

    assertTrue(emergencyInfoRepository.allMedicalProfiles.first().isEmpty())
    assertTrue(emergencyInfoRepository.allEmergencyContacts.first().isEmpty())
  }
}
