package com.example.data.local

import kotlinx.coroutines.flow.Flow

/**
 * Repository pattern implementation for Room-backed parental tasks.
 * Serves reactive Flow<List<ParentalTaskEntity>> and suspend mutation functions.
 */
class ParentalTaskRepository(
  private val taskDao: ParentalTaskDao
) {

  val allTasks: Flow<List<ParentalTaskEntity>> = taskDao.getAllTasks()

  fun getTasksByStatus(status: String): Flow<List<ParentalTaskEntity>> {
    return taskDao.getTasksByStatus(status)
  }

  fun getTasksForMember(member: String): Flow<List<ParentalTaskEntity>> {
    return taskDao.getTasksForMember(member)
  }

  fun getTaskById(id: Long): Flow<ParentalTaskEntity?> {
    return taskDao.getTaskById(id)
  }

  suspend fun insertTask(task: ParentalTaskEntity): Long {
    return taskDao.insertTask(task)
  }

  suspend fun updateTask(task: ParentalTaskEntity) {
    taskDao.updateTask(task)
  }

  suspend fun updateTaskStatus(id: Long, isCompleted: Boolean) {
    taskDao.updateTaskStatus(id, if (isCompleted) "COMPLETED" else "PENDING")
  }

  suspend fun deleteTask(task: ParentalTaskEntity) {
    taskDao.deleteTask(task)
  }

  suspend fun deleteTaskById(id: Long) {
    taskDao.deleteTaskById(id)
  }
}
