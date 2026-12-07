package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.TaskRepository
import com.example.data.local.ParentCareDatabase
import com.example.data.local.ParentalTaskDao
import com.example.model.CareTask
import com.example.model.TaskPriority
import com.example.model.TaskStatus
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
class TaskRepositoryTest {

  private lateinit var database: ParentCareDatabase
  private lateinit var taskDao: ParentalTaskDao
  private lateinit var repository: TaskRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, ParentCareDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    taskDao = database.parentalTaskDao()
    repository = TaskRepository(taskDao)
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun testAddAndRetrieveAllTasks() = runBlocking {
    val id = repository.addTask(
      title = "Pick up Blood Test Reports",
      assignedFamilyMember = "Rahul",
      dueDate = "Apr 24, 2025",
      status = "PENDING",
      relatedParent = "Dad",
      priority = "High",
      notes = "From Dr. Mehta clinic"
    )

    assertTrue("Inserted task ID should be positive", id > 0)

    val tasks = repository.allTasks.first()
    assertEquals(1, tasks.size)

    val task = tasks.first()
    assertEquals(id.toString(), task.id)
    assertEquals("Pick up Blood Test Reports", task.title)
    assertEquals("Rahul", task.assignedToName)
    assertEquals("Dad", task.relatedParent)
    assertEquals("Apr 24, 2025", task.dueDate)
    assertEquals(TaskPriority.HIGH, task.priority)
    assertEquals(TaskStatus.PENDING, task.status)
    assertEquals("From Dr. Mehta clinic", task.notes)
  }

  @Test
  fun testPendingAndCompletedFlows() = runBlocking {
    repository.addTask(
      title = "Groceries",
      assignedFamilyMember = "Mom",
      dueDate = "Apr 25",
      status = "PENDING"
    )

    repository.addTask(
      title = "Pay Power Bill",
      assignedFamilyMember = "Dad",
      dueDate = "Apr 26",
      status = "COMPLETED"
    )

    val pending = repository.pendingTasks.first()
    assertEquals(1, pending.size)
    assertEquals("Groceries", pending.first().title)
    assertEquals(TaskStatus.PENDING, pending.first().status)

    val completed = repository.completedTasks.first()
    assertEquals(1, completed.size)
    assertEquals("Pay Power Bill", completed.first().title)
    assertEquals(TaskStatus.COMPLETED, completed.first().status)
  }

  @Test
  fun testGetTasksForMember() = runBlocking {
    repository.addTask(
      title = "Dad's Eye Checkup Setup",
      assignedFamilyMember = "Rahul",
      dueDate = "May 2",
      status = "PENDING"
    )

    repository.addTask(
      title = "Water Garden",
      assignedFamilyMember = "Dad",
      dueDate = "Today",
      status = "PENDING"
    )

    val rahulTasks = repository.getTasksForMember("Rahul").first()
    assertEquals(1, rahulTasks.size)
    assertEquals("Dad's Eye Checkup Setup", rahulTasks.first().title)

    val dadTasks = repository.getTasksForMember("Dad").first()
    assertEquals(1, dadTasks.size)
    assertEquals("Water Garden", dadTasks.first().title)
  }

  @Test
  fun testToggleTaskCompletion() = runBlocking {
    val id = repository.addTask(
      title = "Check Mom BP",
      assignedFamilyMember = "Rahul",
      dueDate = "Apr 23",
      status = "PENDING"
    )

    // Toggle to COMPLETED
    repository.toggleTaskCompletion(id.toString())
    var tasks = repository.allTasks.first()
    assertEquals(TaskStatus.COMPLETED, tasks.first().status)

    // Toggle back to PENDING
    repository.toggleTaskCompletion(id.toString())
    tasks = repository.allTasks.first()
    assertEquals(TaskStatus.PENDING, tasks.first().status)
  }

  @Test
  fun testInsertCareTaskModelDirectly() = runBlocking {
    val careTask = CareTask(
      id = "0",
      title = "Book Flight Tickets for Parents",
      assignedToName = "Priya",
      relatedParent = "Both",
      dueDate = "May 10, 2025",
      priority = TaskPriority.NORMAL,
      status = TaskStatus.PENDING,
      notes = "Pune to Delhi"
    )

    val id = repository.insertTask(careTask)
    assertTrue(id > 0)

    val tasks = repository.allTasks.first()
    assertEquals(1, tasks.size)
    assertEquals("Book Flight Tickets for Parents", tasks.first().title)
    assertEquals("Priya", tasks.first().assignedToName)
  }

  @Test
  fun testDeleteTask() = runBlocking {
    val id = repository.addTask(
      title = "Discarded reminder",
      assignedFamilyMember = "Mom",
      dueDate = "Today",
      status = "PENDING"
    )

    assertEquals(1, repository.allTasks.first().size)
    repository.deleteTaskById(id)
    assertEquals(0, repository.allTasks.first().size)
  }

  @Test
  fun testSyncFromCloudDeduplicatesNonNumericIdsAndRemovesStaleTasks() = runBlocking {
    val cloudTask = CareTask(
      id = "firestore_doc_abc",
      title = "Refill Dad Medication",
      assignedToName = "Mom",
      relatedParent = "Dad",
      dueDate = "Tomorrow",
      priority = TaskPriority.HIGH,
      status = TaskStatus.PENDING,
      notes = "From pharmacy"
    )

    // Emit the same non-numeric Firestore document twice (simulating multiple snapshot emissions)
    repository.syncFromCloud(listOf(cloudTask))
    repository.syncFromCloud(listOf(cloudTask.copy(status = TaskStatus.COMPLETED)))

    val synced = repository.allTasks.first()
    assertEquals("Sync should not create duplicate rows for non-numeric Firestore IDs", 1, synced.size)
    assertEquals("Refill Dad Medication", synced.first().title)
    assertEquals(TaskStatus.COMPLETED, synced.first().status)
    assertEquals("firestore_doc_abc", repository.getRemoteTaskId(synced.first().id))

    // Removing the task from cloud snapshot should remove the synced local copy
    repository.syncFromCloud(emptyList())
    assertEquals(0, repository.allTasks.first().size)
  }

  @Test
  fun testDeleteCloudSyncedTasksPreservesUnsyncedLocalTasks() = runBlocking {
    val unsyncedId = repository.addTask(
      title = "Offline local task",
      assignedFamilyMember = "Me",
      dueDate = "Today"
    )
    repository.syncFromCloud(
      listOf(
        CareTask(
          id = "cloud_task_1",
          title = "Cloud synced task",
          assignedToName = "Mom",
          relatedParent = "Mom",
          dueDate = "Tomorrow"
        )
      )
    )

    assertEquals(2, repository.allTasks.first().size)
    assertEquals(1, repository.getUnsyncedTasks().size)

    repository.deleteCloudSyncedTasks()

    val remaining = repository.allTasks.first()
    assertEquals(1, remaining.size)
    assertEquals(unsyncedId.toString(), remaining.first().id)
    assertEquals("Offline local task", remaining.first().title)
  }
}
