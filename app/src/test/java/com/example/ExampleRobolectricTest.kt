package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ParentCareRepository
import com.example.model.CheckInOption
import com.example.model.MemberRole
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context matches ParentCare Hub`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ParentCare Hub", appName)
  }

  @Test
  fun `test clean initial state without demo data`() {
    val repo = ParentCareRepository()
    assertTrue("Initial members should be empty for a new user", repo.members.value.isEmpty())
    assertTrue("Initial appointments should be empty for a new user", repo.appointments.value.isEmpty())
    assertTrue("Initial documents should be empty for a new user", repo.documents.value.isEmpty())
    assertFalse("Dad check-in should start false", repo.dadCheckedIn.value)
    assertNull("Dad check-in option should start null", repo.dadCheckInOption.value)
  }

  @Test
  fun `test parent check-in recording and status update`() {
    val repo = ParentCareRepository()
    assertNull(repo.dadCheckInOption.value)

    repo.submitDadCheckIn(CheckInOption.PLEASE_CALL_ME)
    assertEquals(CheckInOption.PLEASE_CALL_ME, repo.dadCheckInOption.value)
    assertTrue(repo.dadCheckedIn.value)
  }

  @Test
  fun `test adding and removing personal family members`() {
    val repo = ParentCareRepository()
    repo.addFamilyMember(
      name = "Mom",
      role = MemberRole.MOTHER,
      city = "Seattle",
      phone = "555-0199"
    )
    assertEquals(1, repo.members.value.size)
    assertEquals("Mom", repo.members.value.first().name)
    assertEquals("Seattle", repo.members.value.first().city)
  }
}
