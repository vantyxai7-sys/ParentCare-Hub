package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class CloudUserCareProfile(
  val familyName: String = "",
  val selectedPlan: String = "Free",
  val momCheckedIn: Boolean = false,
  val momOption: CheckInOption? = null,
  val momLastUpdated: String = "No check-in yet",
  val dadCheckedIn: Boolean = false,
  val dadOption: CheckInOption? = null,
  val dadLastUpdated: String = "No check-in yet"
)

class FirestoreTaskRepository(
  private val db: FirebaseFirestore
) {

  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private val auth = Firebase.auth

  fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observeUserProfile(userId: String): Flow<CloudUserCareProfile?> = flow {
    val docRef = db.collection("users").document(userId)
    emitAll(
      docRef.snapshots().map { snapshot ->
        if (!snapshot.exists()) return@map null
        val data = snapshot.data ?: return@map null
        CloudUserCareProfile(
          familyName = data["familyName"] as? String ?: "",
          selectedPlan = data["selectedPlan"] as? String ?: "Free",
          momCheckedIn = data["momCheckedIn"] as? Boolean ?: false,
          momOption = (data["momOption"] as? String)?.let { raw ->
            enumValues<CheckInOption>().firstOrNull { it.name == raw }
          },
          momLastUpdated = data["momLastUpdated"] as? String ?: "No check-in yet",
          dadCheckedIn = data["dadCheckedIn"] as? Boolean ?: false,
          dadOption = (data["dadOption"] as? String)?.let { raw ->
            enumValues<CheckInOption>().firstOrNull { it.name == raw }
          },
          dadLastUpdated = data["dadLastUpdated"] as? String ?: "No check-in yet"
        )
      }
    )
  }

  suspend fun saveUserProfile(userId: String, profile: CloudUserCareProfile): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
      val docRef = db.collection("users").document(userId)
      val existing = docRef.get().await()

      val cleanFamilyName = profile.familyName.trim().take(100)
      val cleanPlan = if (profile.selectedPlan in listOf("Free", "Family Plus", "Family Pro")) {
        profile.selectedPlan
      } else {
        "Free"
      }

      if (existing.exists()) {
        val updateMap = buildMap<String, Any> {
          put("familyName", cleanFamilyName)
          put("selectedPlan", cleanPlan)
          put("momCheckedIn", profile.momCheckedIn)
          profile.momOption?.let { put("momOption", it.name) }
          put("momLastUpdated", profile.momLastUpdated.take(80))
          put("dadCheckedIn", profile.dadCheckedIn)
          profile.dadOption?.let { put("dadOption", it.name) }
          put("dadLastUpdated", profile.dadLastUpdated.take(80))
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.update(updateMap).await()
      } else {
        val createMap = buildMap<String, Any> {
          put("userId", uid)
          put("familyName", cleanFamilyName)
          put("selectedPlan", cleanPlan)
          put("momCheckedIn", profile.momCheckedIn)
          profile.momOption?.let { put("momOption", it.name) }
          put("momLastUpdated", profile.momLastUpdated.take(80))
          put("dadCheckedIn", profile.dadCheckedIn)
          profile.dadOption?.let { put("dadOption", it.name) }
          put("dadLastUpdated", profile.dadLastUpdated.take(80))
          put("createdAt", FieldValue.serverTimestamp())
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.set(createMap).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  fun observeTasks(): Flow<List<CareTask>> = flow {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      emit(emptyList())
      return@flow
    }

    emitAll(
      db.collection("users").document(uid).collection("tasks")
        .snapshots()
        .map { snapshot ->
          snapshot.documents.mapNotNull { doc ->
            val data = doc.data ?: return@mapNotNull null
            CareTask(
              id = doc.id,
              title = data["title"] as? String ?: "",
              assignedToName = data["assignedFamilyMember"] as? String ?: "",
              relatedParent = data["relatedParent"] as? String ?: "Both",
              dueDate = data["dueDate"] as? String ?: "",
              priority = when ((data["priority"] as? String)?.lowercase()) {
                "high" -> TaskPriority.HIGH
                "low" -> TaskPriority.LOW
                else -> TaskPriority.NORMAL
              },
              status = if (data["status"] == "COMPLETED") TaskStatus.COMPLETED else TaskStatus.PENDING,
              notes = data["notes"] as? String ?: ""
            )
          }
        }
    )
  }

  suspend fun saveTask(task: CareTask): Result<String> {
    val uid = auth.currentUser?.uid
      ?: return Result.failure(IllegalStateException("Sign in with Google to sync tasks to the cloud."))
    val docRef = if (task.id.isNotBlank() && !task.id.startsWith("t_") && task.id.all { it.isLetterOrDigit() || it == '_' || it == '-' }) {
      db.collection("users").document(uid).collection("tasks").document(task.id)
    } else {
      db.collection("users").document(uid).collection("tasks").document()
    }
    val path = "users/$uid/tasks/${docRef.id}"

    return try {
      val cleanTitle = task.title.trim().take(200)
      require(cleanTitle.isNotEmpty()) { "Task title cannot be empty" }
      val cleanMember = task.assignedToName.trim().ifBlank { "Family" }.take(100)
      val cleanParent = task.relatedParent.trim().ifBlank { "Both" }.take(50)
      val cleanDueDate = task.dueDate.trim().take(100)
      val cleanNotes = task.notes.trim().take(1000)

      val snapshot = docRef.get().await()
      if (snapshot.exists()) {
        val updatePayload = mapOf(
          "title" to cleanTitle,
          "assignedFamilyMember" to cleanMember,
          "relatedParent" to cleanParent,
          "dueDate" to cleanDueDate,
          "status" to if (task.status == TaskStatus.COMPLETED) "COMPLETED" else "PENDING",
          "priority" to task.priority.label,
          "notes" to cleanNotes,
          "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.update(updatePayload).await()
      } else {
        val createPayload = mapOf(
          "userId" to uid,
          "title" to cleanTitle,
          "assignedFamilyMember" to cleanMember,
          "relatedParent" to cleanParent,
          "dueDate" to cleanDueDate,
          "status" to if (task.status == TaskStatus.COMPLETED) "COMPLETED" else "PENDING",
          "priority" to task.priority.label,
          "notes" to cleanNotes,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(createPayload).await()
      }
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateTaskStatus(taskId: String, isCompleted: Boolean): Result<Unit> {
    val uid = auth.currentUser?.uid
      ?: return Result.failure(IllegalStateException("User not signed in"))
    val path = "users/$uid/tasks/$taskId"
    return try {
      db.collection("users").document(uid).collection("tasks").document(taskId)
        .update(
          mapOf(
            "status" to if (isCompleted) "COMPLETED" else "PENDING",
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteTask(taskId: String): Result<Unit> {
    val uid = auth.currentUser?.uid
      ?: return Result.failure(IllegalStateException("User not signed in"))
    val path = "users/$uid/tasks/$taskId"
    return try {
      db.collection("users").document(uid).collection("tasks").document(taskId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }
}
