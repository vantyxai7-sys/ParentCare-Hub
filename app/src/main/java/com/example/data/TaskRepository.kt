package com.example.data

import android.content.Context
import com.example.data.local.ParentCareDatabase
import com.example.data.local.ParentalTaskDao
import com.example.data.local.ParentalTaskEntity
import com.example.model.CareTask
import com.example.model.TaskPriority
import com.example.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * TaskRepository handles interactions between the Room database and the UI layer,
 * simplifying data management by bridging Room entities (ParentalTaskEntity)
 * and UI models (CareTask), providing reactive flows, and suspend CRUD operations.
 */
class TaskRepository(
  private val taskDao: ParentalTaskDao
) {

  /**
   * Reactive Flow of all parental tasks mapped to the UI domain model (CareTask).
   */
  val allTasks: Flow<List<CareTask>> = taskDao.getAllTasks().map { entities ->
    entities.map { it.toCareTask() }
  }

  /**
   * Reactive Flow of only pending parental tasks.
   */
  val pendingTasks: Flow<List<CareTask>> = taskDao.getTasksByStatus("PENDING").map { entities ->
    entities.map { it.toCareTask() }
  }

  /**
   * Reactive Flow of completed parental tasks.
   */
  val completedTasks: Flow<List<CareTask>> = taskDao.getTasksByStatus("COMPLETED").map { entities ->
    entities.map { it.toCareTask() }
  }

  /**
   * Retrieve tasks assigned to a specific family member (e.g., "Rahul", "Mom", "Dad").
   */
  fun getTasksForMember(member: String): Flow<List<CareTask>> {
    return taskDao.getTasksForMember(member).map { entities ->
      entities.map { it.toCareTask() }
    }
  }

  /**
   * Direct access to raw Room entities stream.
   */
  val allEntities: Flow<List<ParentalTaskEntity>> = taskDao.getAllTasks()

  /**
   * Adds a new task directly from UI input parameters.
   */
  suspend fun addTask(
    title: String,
    assignedFamilyMember: String,
    dueDate: String,
    status: String = "PENDING",
    relatedParent: String = "Both",
    priority: String = "Normal",
    notes: String = "",
    remoteId: String = ""
  ): Long {
    val entity = ParentalTaskEntity(
      title = title,
      dueDate = dueDate,
      status = status,
      assignedFamilyMember = assignedFamilyMember,
      relatedParent = relatedParent,
      priority = priority,
      notes = notes,
      remoteId = remoteId
    )
    return taskDao.insertTask(entity)
  }

  /**
   * Inserts a task from the CareTask domain model.
   */
  suspend fun insertTask(task: CareTask): Long {
    return taskDao.insertTask(task.toEntity())
  }

  /**
   * Batch inserts tasks into the Room database.
   */
  suspend fun insertAll(tasks: List<CareTask>) {
    taskDao.insertAll(tasks.map { it.toEntity() })
  }

  /**
   * Synchronizes tasks from Firestore without creating duplicate Room rows for non-numeric IDs,
   * and removes locally cached cloud tasks that were deleted remotely.
   */
  suspend fun syncFromCloud(cloudTasks: List<CareTask>) {
    val existingLocal = taskDao.getAllTasksOnce()
    val cloudIds = cloudTasks.map { it.id }.toSet()

    // Remove previously cloud-synced tasks that no longer exist in Firestore
    existingLocal
      .filter { it.remoteId.isNotBlank() && it.remoteId !in cloudIds }
      .forEach { stale -> taskDao.deleteTaskById(stale.id) }

    val toUpsert = cloudTasks.map { cloudTask ->
      val matchedByRemote = existingLocal.find { it.remoteId == cloudTask.id }
      val numericId = cloudTask.id.toLongOrNull()
      val matchedById = if (numericId != null) existingLocal.find { it.id == numericId } else null
      val matchedUnsyncedByContent = existingLocal.find {
        it.remoteId.isBlank() &&
          it.title.equals(cloudTask.title, ignoreCase = true) &&
          it.dueDate.equals(cloudTask.dueDate, ignoreCase = true) &&
          it.assignedFamilyMember.equals(cloudTask.assignedToName, ignoreCase = true)
      }
      val existing = matchedByRemote ?: matchedById ?: matchedUnsyncedByContent

      if (existing != null) {
        cloudTask.toEntity().copy(
          id = existing.id,
          createdAt = existing.createdAt,
          remoteId = cloudTask.id
        )
      } else {
        cloudTask.toEntity().copy(
          id = numericId ?: 0L,
          remoteId = cloudTask.id
        )
      }
    }

    if (toUpsert.isNotEmpty()) {
      taskDao.insertAll(toUpsert)
    }
  }

  suspend fun getUnsyncedTasks(): List<ParentalTaskEntity> {
    return taskDao.getUnsyncedTasks()
  }

  suspend fun markTaskSynced(localId: Long, remoteId: String) {
    taskDao.updateRemoteId(localId, remoteId)
  }

  suspend fun getRemoteTaskId(taskId: String): String {
    val idLong = taskId.toLongOrNull()
    val entity = if (idLong != null) {
      taskDao.getTaskById(idLong).first()
    } else {
      taskDao.getTaskByRemoteId(taskId)
    }
    return entity?.remoteId?.takeIf { it.isNotBlank() } ?: taskId
  }

  /**
   * Toggles completion status of a task by ID or remote ID.
   */
  suspend fun toggleTaskCompletion(taskId: String) {
    val id = taskId.toLongOrNull()
    val entity = if (id != null) {
      taskDao.getTaskById(id).first()
    } else {
      taskDao.getTaskByRemoteId(taskId)
    }
    if (entity != null) {
      val nextStatus = if (entity.status == "COMPLETED") "PENDING" else "COMPLETED"
      taskDao.updateTaskStatus(entity.id, nextStatus)
    }
  }

  /**
   * Updates task status explicitly.
   */
  suspend fun updateTaskStatus(id: Long, isCompleted: Boolean) {
    taskDao.updateTaskStatus(id, if (isCompleted) "COMPLETED" else "PENDING")
  }

  /**
   * Deletes a task by ID.
   */
  suspend fun deleteTaskById(id: Long) {
    taskDao.deleteTaskById(id)
  }

  /**
   * Deletes a task by numeric ID or remote ID.
   */
  suspend fun deleteTaskByIdOrRemoteId(taskId: String) {
    val idLong = taskId.toLongOrNull()
    if (idLong != null) {
      taskDao.deleteTaskById(idLong)
    } else {
      taskDao.deleteTaskByRemoteId(taskId)
    }
  }

  /**
   * Deletes only tasks synced from a cloud account (used on sign-out).
   */
  suspend fun deleteCloudSyncedTasks() {
    taskDao.deleteCloudSyncedTasks()
  }

  /**
   * Deletes all tasks in the database.
   */
  suspend fun deleteAllTasks() {
    taskDao.deleteAllTasks()
  }

  companion object {
    @Volatile
    private var INSTANCE: TaskRepository? = null

    /**
     * Singleton factory provider for TaskRepository.
     */
    fun getInstance(context: Context): TaskRepository {
      return INSTANCE ?: synchronized(this) {
        val database = ParentCareDatabase.getInstance(context)
        val instance = TaskRepository(database.parentalTaskDao())
        INSTANCE = instance
        instance
      }
    }
  }
}

/**
 * Extension mapper: Converts Room ParentalTaskEntity to UI CareTask model.
 */
fun ParentalTaskEntity.toCareTask(): CareTask {
  return CareTask(
    id = id.toString(),
    title = title,
    assignedToName = assignedFamilyMember,
    relatedParent = relatedParent,
    dueDate = dueDate,
    priority = when (priority.lowercase()) {
      "high" -> TaskPriority.HIGH
      "low" -> TaskPriority.LOW
      else -> TaskPriority.NORMAL
    },
    status = if (status == "COMPLETED") TaskStatus.COMPLETED else TaskStatus.PENDING,
    notes = notes
  )
}

/**
 * Extension mapper: Converts UI CareTask model to Room ParentalTaskEntity.
 */
fun CareTask.toEntity(): ParentalTaskEntity {
  return ParentalTaskEntity(
    id = id.toLongOrNull() ?: 0L,
    title = title,
    dueDate = dueDate,
    status = if (status == TaskStatus.COMPLETED) "COMPLETED" else "PENDING",
    assignedFamilyMember = assignedToName,
    relatedParent = relatedParent,
    priority = priority.label,
    notes = notes
  )
}
