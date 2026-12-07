package com.example

import com.example.data.ParentCareRepository
import com.example.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ParentCareRepositoryTest {

  private lateinit var repo: ParentCareRepository

  @Before
  fun setUp() {
    repo = ParentCareRepository()
  }

  @Test
  fun testCleanInitialState() {
    assertTrue(repo.members.value.isEmpty())
    assertTrue(repo.tasks.value.isEmpty())
    assertTrue(repo.appointments.value.isEmpty())
    assertTrue(repo.documents.value.isEmpty())
    assertTrue(repo.notifications.value.isEmpty())
    assertTrue(repo.chatMessages.value.isEmpty())
    assertEquals("", repo.familyName.value)
  }

  @Test
  fun testAddAndRemoveFamilyMembers() {
    repo.addFamilyMember("Mom", MemberRole.MOTHER, "Boston", "+1 555-0101")
    repo.addFamilyMember("Dad", MemberRole.FATHER, "Boston", "+1 555-0102")

    assertEquals(2, repo.members.value.size)
    val dad = repo.members.value.first { it.name == "Dad" }
    assertEquals("Boston", dad.city)
    assertEquals("+1 555-0102", dad.phone)
    assertTrue(dad.isActive)

    repo.removeFamilyMember(dad.id)
    assertEquals(1, repo.members.value.size)
    assertEquals("Mom", repo.members.value.first().name)
  }

  @Test
  fun testSubmitMomAndDadCheckIn() {
    assertFalse(repo.dadCheckedIn.value)
    assertNull(repo.dadCheckInOption.value)

    repo.submitParentCheckIn("Dad", CheckInOption.PLEASE_CALL_ME)
    assertEquals(CheckInOption.PLEASE_CALL_ME, repo.dadCheckInOption.value)
    assertTrue(repo.dadCheckedIn.value)

    repo.submitParentCheckIn("Mom", CheckInOption.DOING_GOOD)
    assertEquals(CheckInOption.DOING_GOOD, repo.momCheckInOption.value)
    assertTrue(repo.momCheckedIn.value)
  }

  @Test
  fun testAddToggleAndDeleteAppointment() {
    assertEquals(0, repo.appointments.value.size)
    repo.addAppointment(
      title = "Eye Checkup",
      doctorOrClinic = "Vision Care Clinic",
      dateTime = "May 15 • 2:00 PM",
      location = "Main St",
      type = AppointmentType.DOCTOR
    )

    assertEquals(1, repo.appointments.value.size)
    val added = repo.appointments.value.first()
    assertEquals("Eye Checkup", added.title)
    assertFalse(added.isPast)

    repo.toggleAppointmentPast(added.id)
    assertTrue(repo.appointments.value.first().isPast)

    repo.deleteAppointment(added.id)
    assertTrue(repo.appointments.value.isEmpty())
  }

  @Test
  fun testAddAndDeleteDocumentsAndNotifications() {
    repo.addDocument("Insurance Card", DocumentCategory.INSURANCE, "PDF")
    assertEquals(1, repo.documents.value.size)
    assertEquals("Insurance Card", repo.documents.value[0].title)

    // Adding a document also records an activity notification
    assertFalse(repo.notifications.value.isEmpty())

    val docId = repo.documents.value.first().id
    repo.deleteDocument(docId)
    assertTrue(repo.documents.value.isEmpty())

    repo.clearNotifications()
    assertTrue(repo.notifications.value.isEmpty())
  }

  @Test
  fun testUpdateFamilyNameAndSelectPlan() {
    repo.updateFamilyName("Taylor Family")
    assertEquals("Taylor Family", repo.familyName.value)

    repo.selectPlan("Family Plus")
    assertEquals("Family Plus", repo.selectedPlanName.value)
  }

  @Test
  fun testAllPlansAreFreeInV1() {
    assertTrue(repo.subscriptionPlans.isNotEmpty())
    assertTrue(repo.subscriptionPlans.all { it.price == "$0" })
  }
}
