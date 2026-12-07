package com.example.ui

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.TaskRepository
import com.example.model.TaskPriority
import com.example.model.TaskStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TaskEntryScreenTest {

  private lateinit var application: Application
  private lateinit var repository: TaskRepository

  @Before
  fun setup() {
    application = ApplicationProvider.getApplicationContext()
    repository = TaskRepository.getInstance(application)
  }

  @Test
  fun testTaskEntryScreenInsertionFlow() = runBlocking {
    val initialTasks = repository.allTasks.first()
    val initialCount = initialTasks.size

    // Simulate TaskEntryScreen save action
    val newId = repository.addTask(
      title = "Pick up prescription from pharmacy",
      assignedFamilyMember = "Mom",
      dueDate = "Apr 28, 2025",
      status = "PENDING",
      relatedParent = "Mom",
      priority = TaskPriority.NORMAL.label,
      notes = "Blood pressure pills"
    )

    assertTrue("Inserted ID must be valid", newId > 0)

    val updatedTasks = repository.allTasks.first()
    assertEquals(initialCount + 1, updatedTasks.size)

    val inserted = updatedTasks.find { it.id == newId.toString() }
    assertNotNull("Inserted task must exist in Room database", inserted)
    assertEquals("Pick up prescription from pharmacy", inserted?.title)
    assertEquals("Apr 28, 2025", inserted?.dueDate)
    assertEquals("Mom", inserted?.assignedToName)
    assertEquals(TaskStatus.PENDING, inserted?.status)
  }
}
