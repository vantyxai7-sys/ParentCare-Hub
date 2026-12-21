package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.MedicationRepository
import com.example.data.local.ParentCareDao
import com.example.data.local.ParentCareDatabase
import com.example.model.MedicationDoseStatus
import com.example.model.MedicationFrequency
import com.example.model.MedicationTimeSlot
import com.example.notifications.MedicationReminderScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MedicationRoomTest {

  private lateinit var database: ParentCareDatabase
  private lateinit var parentCareDao: ParentCareDao
  private lateinit var medicationRepository: MedicationRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, ParentCareDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    parentCareDao = database.parentCareDao()
    medicationRepository = MedicationRepository(database.medicationDao())
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun medicationCrud_persistsAndTogglesReminder() = runBlocking {
    val saved = medicationRepository.addMedication(
      name = "Lisinopril",
      dosage = "10 mg",
      relatedParent = "Mom",
      frequency = MedicationFrequency.DAILY,
      timeSlot = MedicationTimeSlot.MORNING,
      hour = 8,
      minute = 15,
      reminderEnabled = true,
      instructions = "Take with water",
      prescribedBy = "Dr. Patel",
      stockRemaining = 10
    )

    assertTrue(saved.id.toLong() > 0L)
    assertEquals("8:15 AM", saved.formattedTime)
    assertTrue(saved.reminderEnabled)
    assertFalse(saved.isLowStock)

    val toggled = medicationRepository.toggleReminder(saved.id, false)
    assertNotNull(toggled)
    assertFalse(toggled!!.reminderEnabled)

    val updated = medicationRepository.updateMedication(
      toggled.copy(dosage = "20 mg", stockRemaining = 4)
    )
    assertNotNull(updated)
    assertEquals("20 mg", updated!!.dosage)
    assertTrue(updated.isLowStock)

    medicationRepository.deleteMedication(saved.id)
    assertTrue(medicationRepository.allMedications.first().isEmpty())
  }

  @Test
  fun asNeededMedication_disablesAutomaticReminder() = runBlocking {
    val saved = medicationRepository.addMedication(
      name = "Acetaminophen",
      dosage = "500 mg",
      relatedParent = "Dad",
      frequency = MedicationFrequency.AS_NEEDED,
      timeSlot = MedicationTimeSlot.AFTERNOON,
      hour = 13,
      minute = 0,
      reminderEnabled = true
    )

    assertFalse(saved.reminderEnabled)
    val toggled = medicationRepository.toggleReminder(saved.id, true)
    assertFalse(toggled!!.reminderEnabled)
  }

  @Test
  fun doseLogging_updatesStockAndTracksBothParentsSeparately() = runBlocking {
    val med = medicationRepository.addMedication(
      name = "Vitamin D3",
      dosage = "1000 IU",
      relatedParent = "Both",
      frequency = MedicationFrequency.DAILY,
      timeSlot = MedicationTimeSlot.MORNING,
      hour = 9,
      minute = 0,
      reminderEnabled = true,
      stockRemaining = 6
    )

    val dateKey = "2026-12-20"
    medicationRepository.recordDose(med, "Mom", MedicationDoseStatus.TAKEN, dateKey = dateKey)
    assertEquals(5, medicationRepository.getMedicationById(med.id)?.stockRemaining)

    // Dad's dose is tracked independently
    medicationRepository.recordDose(med, "Dad", MedicationDoseStatus.SKIPPED, dateKey = dateKey)
    assertEquals(5, medicationRepository.getMedicationById(med.id)?.stockRemaining)

    val logs = medicationRepository.logsForDate(dateKey).first()
    assertEquals(2, logs.size)

    // Switching Dad from SKIPPED to TAKEN decrements stock
    medicationRepository.recordDose(med, "Dad", MedicationDoseStatus.TAKEN, dateKey = dateKey)
    assertEquals(4, medicationRepository.getMedicationById(med.id)?.stockRemaining)

    // Undoing Mom's TAKEN dose restores stock
    medicationRepository.undoDose(med.id, "Mom", dateKey = dateKey)
    assertEquals(5, medicationRepository.getMedicationById(med.id)?.stockRemaining)
    assertEquals(1, medicationRepository.logsForDate(dateKey).first().size)
  }

  @Test
  fun clearAllCareData_removesMedicationsAndLogs() = runBlocking {
    val med = medicationRepository.addMedication(
      name = "Metformin",
      dosage = "500 mg",
      relatedParent = "Dad",
      frequency = MedicationFrequency.DAILY,
      timeSlot = MedicationTimeSlot.EVENING,
      hour = 18,
      minute = 0,
      reminderEnabled = true
    )
    medicationRepository.recordDose(med, "Dad", MedicationDoseStatus.TAKEN, dateKey = "2026-12-20")

    parentCareDao.clearAllCareData()

    assertTrue(medicationRepository.allMedications.first().isEmpty())
    assertTrue(medicationRepository.allLogs.first().isEmpty())
  }

  @Test
  fun computeNextTriggerMillis_advancesPastTimesAndWeeklyInterval() {
    val baseCal = Calendar.getInstance().apply {
      set(2026, Calendar.DECEMBER, 20, 10, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val now = baseCal.timeInMillis

    // Future time today stays on same day
    val laterToday = MedicationReminderScheduler.computeNextTriggerMillis(
      hour = 14,
      minute = 30,
      frequency = MedicationFrequency.DAILY,
      nowMillis = now
    )
    val laterCal = Calendar.getInstance().apply { timeInMillis = laterToday }
    assertEquals(20, laterCal.get(Calendar.DAY_OF_MONTH))
    assertEquals(14, laterCal.get(Calendar.HOUR_OF_DAY))
    assertEquals(30, laterCal.get(Calendar.MINUTE))

    // Past time today rolls to tomorrow
    val tomorrow = MedicationReminderScheduler.computeNextTriggerMillis(
      hour = 8,
      minute = 0,
      frequency = MedicationFrequency.DAILY,
      nowMillis = now
    )
    val tomorrowCal = Calendar.getInstance().apply { timeInMillis = tomorrow }
    assertEquals(21, tomorrowCal.get(Calendar.DAY_OF_MONTH))

    // Forced next cycle for weekly jumps +7 days
    val nextWeek = MedicationReminderScheduler.computeNextTriggerMillis(
      hour = 10,
      minute = 0,
      frequency = MedicationFrequency.WEEKLY,
      nowMillis = now,
      forceNextCycle = true
    )
    val nextWeekCal = Calendar.getInstance().apply { timeInMillis = nextWeek }
    assertEquals(27, nextWeekCal.get(Calendar.DAY_OF_MONTH))
  }
}
