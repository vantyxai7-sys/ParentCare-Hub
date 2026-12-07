package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppointmentRepository
import com.example.data.HealthCheckInRepository
import com.example.data.TaskRepository
import com.example.data.local.AppointmentEntity
import com.example.data.local.HealthCheckInEntity
import com.example.data.local.ParentCareDao
import com.example.data.local.ParentCareDatabase
import com.example.data.local.ParentalTaskEntity
import com.example.model.AppointmentType
import com.example.model.CheckInOption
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
class ParentCareRoomSchemaTest {

  private lateinit var database: ParentCareDatabase
  private lateinit var parentCareDao: ParentCareDao
  private lateinit var taskRepository: TaskRepository
  private lateinit var appointmentRepository: AppointmentRepository
  private lateinit var healthCheckInRepository: HealthCheckInRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, ParentCareDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    parentCareDao = database.parentCareDao()
    taskRepository = TaskRepository(database.parentalTaskDao())
    appointmentRepository = AppointmentRepository(database.appointmentDao())
    healthCheckInRepository = HealthCheckInRepository(database.healthCheckInDao())
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun parentCareDao_supportsFullCrudAcrossAllThreeTables() = runBlocking {
    // 1. Parental Task CRUD
    val taskId = parentCareDao.insertParentalTask(
      ParentalTaskEntity(
        title = "Pick up blood pressure monitor",
        dueDate = "Tomorrow",
        assignedFamilyMember = "Sam"
      )
    )
    assertTrue(taskId > 0)
    val insertedTask = parentCareDao.getParentalTaskById(taskId).first()
    assertNotNull(insertedTask)
    assertEquals("PENDING", insertedTask?.status)

    parentCareDao.updateParentalTask(insertedTask!!.copy(title = "Pick up BP monitor & strips", status = "COMPLETED"))
    assertEquals("COMPLETED", parentCareDao.getParentalTaskById(taskId).first()?.status)

    // 2. Appointment CRUD
    val apptId = parentCareDao.insertAppointment(
      AppointmentEntity(
        title = "Ophthalmology Checkup",
        doctorOrClinic = "Dr. Patel",
        dateTimeDisplay = "Dec 12 • 11:00 AM",
        location = "Vision Center",
        appointmentType = AppointmentType.DOCTOR.name,
        relatedParent = "Mom"
      )
    )
    assertTrue(apptId > 0)
    val insertedAppt = parentCareDao.getAppointmentById(apptId).first()
    assertNotNull(insertedAppt)
    parentCareDao.updateAppointment(insertedAppt!!.copy(location = "Vision Center Suite 200", isPast = true))
    assertEquals(1, parentCareDao.getPastAppointments().first().size)

    // 3. Health Check-in Log CRUD
    val checkInId = parentCareDao.insertHealthCheckIn(
      HealthCheckInEntity(
        parentName = "Mom",
        statusOption = CheckInOption.DOING_GOOD.name,
        statusLabel = CheckInOption.DOING_GOOD.label,
        timestampDisplay = "Dec 6 • 9:00 AM",
        notes = "Slept well"
      )
    )
    assertTrue(checkInId > 0)
    val insertedLog = parentCareDao.getHealthCheckInById(checkInId).first()
    assertNotNull(insertedLog)
    parentCareDao.updateHealthCheckIn(insertedLog!!.copy(notes = "Slept well & had breakfast"))
    assertEquals("Slept well & had breakfast", parentCareDao.getHealthCheckInById(checkInId).first()?.notes)

    // 4. Atomic multi-table clear
    parentCareDao.clearAllCareData()
    assertTrue(parentCareDao.getAllParentalTasks().first().isEmpty())
    assertTrue(parentCareDao.getAllAppointments().first().isEmpty())
    assertTrue(parentCareDao.getAllHealthCheckIns().first().isEmpty())
  }

  @Test
  fun appointmentsTable_supportsOfflineCrudAndUpcomingPastFiltering() = runBlocking {
    val id1 = appointmentRepository.addAppointment(
      title = "Cardiology Follow-up",
      doctorOrClinic = "Dr. Sharma • Heart Clinic",
      dateTimeDisplay = "Dec 2 • 10:00 AM",
      location = "Suite 402",
      type = AppointmentType.DOCTOR,
      relatedParent = "Dad"
    )
    val id2 = appointmentRepository.addAppointment(
      title = "Quarterly Blood Panel",
      doctorOrClinic = "Quest Diagnostics",
      dateTimeDisplay = "Dec 5 • 8:30 AM",
      location = "Main Ave",
      type = AppointmentType.LAB,
      relatedParent = "Mom"
    )

    assertTrue(id1 > 0 && id2 > 0)
    assertEquals(2, appointmentRepository.allAppointments.first().size)
    assertEquals(2, appointmentRepository.upcomingAppointments.first().size)
    assertEquals(0, appointmentRepository.pastAppointments.first().size)

    // Toggle first appointment to past
    appointmentRepository.toggleAppointmentPast(id1.toString())
    val upcoming = appointmentRepository.upcomingAppointments.first()
    val past = appointmentRepository.pastAppointments.first()
    assertEquals(1, upcoming.size)
    assertEquals("Quarterly Blood Panel", upcoming.first().title)
    assertEquals(AppointmentType.LAB, upcoming.first().appointmentType)
    assertEquals(1, past.size)
    assertEquals("Cardiology Follow-up", past.first().title)

    // Delete appointment
    appointmentRepository.deleteAppointment(id2.toString())
    assertEquals(1, appointmentRepository.allAppointments.first().size)
  }

  @Test
  fun healthCheckInLogsTable_storesChronologicalHistoryAndLatestPerParent() = runBlocking {
    healthCheckInRepository.recordCheckIn(
      parentName = "Mom",
      option = CheckInOption.DOING_GOOD,
      notes = "Took morning walk",
      timestampDisplay = "Nov 28 • 9:00 AM",
      recordedAt = 1_000L
    )
    val latestMomId = healthCheckInRepository.recordCheckIn(
      parentName = "Mom",
      option = CheckInOption.PLEASE_CALL_ME,
      notes = "Question about refill",
      timestampDisplay = "Nov 29 • 8:15 AM",
      recordedAt = 2_000L
    )
    healthCheckInRepository.recordCheckIn(
      parentName = "Dad",
      option = CheckInOption.DOING_GOOD,
      timestampDisplay = "Nov 29 • 8:30 AM",
      recordedAt = 3_000L
    )

    val allLogs = healthCheckInRepository.allCheckInLogs.first()
    assertEquals(3, allLogs.size)
    assertEquals("Dad", allLogs.first().parentName)

    val momLogs = healthCheckInRepository.logsForParent("mom").first()
    assertEquals(2, momLogs.size)
    assertEquals(CheckInOption.PLEASE_CALL_ME, momLogs.first().option)

    val latestMom = healthCheckInRepository.latestForParent("Mom").first()
    assertNotNull(latestMom)
    assertEquals(latestMomId.toString(), latestMom?.id)
    assertEquals("Question about refill", latestMom?.notes)

    healthCheckInRepository.deleteCheckIn(latestMomId.toString())
    assertEquals(1, healthCheckInRepository.logsForParent("Mom").first().size)
  }

  @Test
  fun allThreeOfflineTables_coexistInParentCareDatabase() = runBlocking {
    taskRepository.addTask(
      title = "Refill insulin",
      assignedFamilyMember = "Alex",
      dueDate = "Today"
    )
    appointmentRepository.addAppointment(
      title = "Dental Cleaning",
      doctorOrClinic = "Bright Smile Dental",
      dateTimeDisplay = "Dec 10 • 2:00 PM",
      type = AppointmentType.DENTAL
    )
    healthCheckInRepository.recordCheckIn(
      parentName = "Dad",
      option = CheckInOption.NEED_HELP,
      notes = "Needs ride to pharmacy"
    )

    assertEquals(1, taskRepository.allTasks.first().size)
    assertEquals(1, appointmentRepository.allAppointments.first().size)
    assertEquals(1, healthCheckInRepository.allCheckInLogs.first().size)
  }
}
