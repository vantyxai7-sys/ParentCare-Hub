package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ParentCareDatabase
import com.example.data.local.ParentalTaskDao
import com.example.data.local.ParentalTaskEntity
import com.example.data.local.ParentalTaskRepository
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
class ParentalTaskRoomTest {

  private lateinit var database: ParentCareDatabase
  private lateinit var taskDao: ParentalTaskDao
  private lateinit var repository: ParentalTaskRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    // In-memory Room database for fast local JVM testing
    database = Room.inMemoryDatabaseBuilder(context, ParentCareDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    taskDao = database.parentalTaskDao()
    repository = ParentalTaskRepository(taskDao)
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun testInsertAndRetrieveParentalTask() = runBlocking {
    val task = ParentalTaskEntity(
      title = "Buy BP Medicine",
      dueDate = "Apr 28, 2025",
      status = "PENDING",
      assignedFamilyMember = "Rahul",
      relatedParent = "Dad",
      priority = "High",
      notes = "From Apollo Pharmacy"
    )

    val id = repository.insertTask(task)
    assertTrue("Task ID should be positive auto-generated", id > 0)

    val allTasks = repository.allTasks.first()
    assertEquals(1, allTasks.size)

    val retrieved = allTasks.first()
    assertEquals("Buy BP Medicine", retrieved.title)
    assertEquals("Apr 28, 2025", retrieved.dueDate)
    assertEquals("PENDING", retrieved.status)
    assertEquals("Rahul", retrieved.assignedFamilyMember)
    assertEquals("Dad", retrieved.relatedParent)
    assertEquals("High", retrieved.priority)
    assertEquals("From Apollo Pharmacy", retrieved.notes)
  }

  @Test
  fun testFilterByStatus() = runBlocking {
    val task1 = ParentalTaskEntity(
      title = "Reports",
      dueDate = "Apr 24",
      status = "PENDING",
      assignedFamilyMember = "Rahul"
    )
    val task2 = ParentalTaskEntity(
      title = "Groceries",
      dueDate = "Apr 25",
      status = "COMPLETED",
      assignedFamilyMember = "Mom"
    )

    repository.insertTask(task1)
    repository.insertTask(task2)

    val pending = repository.getTasksByStatus("PENDING").first()
    assertEquals(1, pending.size)
    assertEquals("Reports", pending.first().title)

    val completed = repository.getTasksByStatus("COMPLETED").first()
    assertEquals(1, completed.size)
    assertEquals("Groceries", completed.first().title)
  }

  @Test
  fun testFilterByAssignedFamilyMember() = runBlocking {
    val task1 = ParentalTaskEntity(
      title = "Pay Electricity Bill",
      dueDate = "Apr 26",
      status = "PENDING",
      assignedFamilyMember = "Dad"
    )
    val task2 = ParentalTaskEntity(
      title = "Collect Medical Reports",
      dueDate = "Apr 24",
      status = "PENDING",
      assignedFamilyMember = "Rahul"
    )

    repository.insertTask(task1)
    repository.insertTask(task2)

    val dadTasks = repository.getTasksForMember("Dad").first()
    assertEquals(1, dadTasks.size)
    assertEquals("Pay Electricity Bill", dadTasks.first().title)

    val rahulTasks = repository.getTasksForMember("Rahul").first()
    assertEquals(1, rahulTasks.size)
    assertEquals("Collect Medical Reports", rahulTasks.first().title)
  }

  @Test
  fun testUpdateTaskStatus() = runBlocking {
    val task = ParentalTaskEntity(
      title = "Morning walk with Dad",
      dueDate = "Today",
      status = "PENDING",
      assignedFamilyMember = "Rahul"
    )

    val id = repository.insertTask(task)
    repository.updateTaskStatus(id, isCompleted = true)

    val updated = repository.getTaskById(id).first()
    assertNotNull(updated)
    assertEquals("COMPLETED", updated?.status)
  }

  @Test
  fun testDeleteTask() = runBlocking {
    val task = ParentalTaskEntity(
      title = "Temporary task",
      dueDate = "Tomorrow",
      status = "PENDING",
      assignedFamilyMember = "Priya"
    )

    val id = repository.insertTask(task)
    assertEquals(1, repository.allTasks.first().size)

    repository.deleteTaskById(id)
    assertEquals(0, repository.allTasks.first().size)
  }
}
