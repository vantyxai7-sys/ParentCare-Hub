package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ParentCareGeminiService
import com.example.audio.VoiceAudioRecorder
import com.example.data.AppointmentRepository
import com.example.data.EmergencyInfoRepository
import com.example.data.HealthCheckInRepository
import com.example.data.MedicationRepository
import com.example.data.ParentCareLocalRepository
import com.example.data.ParentCareRepository
import com.example.data.TaskRepository
import com.example.data.remote.CloudUserCareProfile
import com.example.data.remote.FirestoreTaskRepository
import com.example.data.remote.friendlyFirestoreMessage
import com.example.model.*
import com.example.notifications.MedicationReminderScheduler
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "ParentCareVM"

enum class AppointmentTab {
  UPCOMING,
  PAST
}

class ParentCareViewModel(
  application: Application
) : AndroidViewModel(application) {

  private val repository = ParentCareRepository(application)
  private val localRepository = ParentCareLocalRepository.getInstance(application)
  private val taskRepository = TaskRepository.getInstance(application)
  private val appointmentRepository = AppointmentRepository.getInstance(application)
  private val healthCheckInRepository = HealthCheckInRepository.getInstance(application)
  private val medicationRepository = MedicationRepository.getInstance(application)
  private val emergencyInfoRepository = EmergencyInfoRepository.getInstance(application)
  private val reminderScheduler = MedicationReminderScheduler(application)
  private val firestoreRepository = FirestoreTaskRepository(application)
  private val geminiService = ParentCareGeminiService()
  private val audioRecorder = VoiceAudioRecorder()

  val familyName: StateFlow<String> = repository.familyName
  val selectedPlanName: StateFlow<String> = repository.selectedPlanName
  val members: StateFlow<List<FamilyMember>> = repository.members
  val subscriptionPlans: List<SubscriptionPlan> = repository.subscriptionPlans

  val momCheckedIn: StateFlow<Boolean> = repository.momCheckedIn
  val momCheckInOption: StateFlow<CheckInOption?> = repository.momCheckInOption
  val momLastUpdated: StateFlow<String> = repository.momLastUpdated

  val dadCheckedIn: StateFlow<Boolean> = repository.dadCheckedIn
  val dadCheckInOption: StateFlow<CheckInOption?> = repository.dadCheckInOption
  val dadLastUpdated: StateFlow<String> = repository.dadLastUpdated

  private val _selectedCheckInParent = MutableStateFlow("Dad")
  val selectedCheckInParent: StateFlow<String> = _selectedCheckInParent.asStateFlow()

  // Tasks backed by Room SQLite database and synchronized with Firestore
  val tasks: StateFlow<List<CareTask>> = taskRepository.allTasks
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  // Appointments backed by Room SQLite database for offline access
  val appointments: StateFlow<List<CareAppointment>> = appointmentRepository.allAppointments
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  // Historical health check-in logs backed by Room SQLite database for offline access
  val healthCheckInLogs: StateFlow<List<HealthCheckInLog>> = healthCheckInRepository.allCheckInLogs
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  // Medications and daily intake logs backed by Room SQLite database for offline access
  val medications: StateFlow<List<Medication>> = medicationRepository.allMedications
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val medicationLogs: StateFlow<List<MedicationLog>> = medicationRepository.allLogs
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val todayDateKey: String
    get() = MedicationRepository.currentDateKey()

  // Emergency contacts and per-parent medical info cards backed by Room
  val medicalProfiles: StateFlow<List<ParentMedicalProfile>> = emergencyInfoRepository.allMedicalProfiles
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val emergencyContacts: StateFlow<List<EmergencyContact>> = emergencyInfoRepository.allEmergencyContacts
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val localEmergencyNumber: StateFlow<String> = repository.localEmergencyNumber

  val documents: StateFlow<List<CareDocument>> = repository.documents
  val notifications: StateFlow<List<CareNotification>> = repository.notifications

  private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
  val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

  private val _isChatLoading = MutableStateFlow(false)
  val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

  private val _selectedAiTier = MutableStateFlow(AiModelTier.AUTO)
  val selectedAiTier: StateFlow<AiModelTier> = _selectedAiTier.asStateFlow()

  val isRecordingAudio: StateFlow<Boolean> = audioRecorder.isRecording
  val recordingAmplitude: StateFlow<Float> = audioRecorder.amplitude

  private val _isTranscribingAudio = MutableStateFlow(false)
  val isTranscribingAudio: StateFlow<Boolean> = _isTranscribingAudio.asStateFlow()

  private val _transcribedDraftEvent = MutableStateFlow<String?>(null)
  val transcribedDraftEvent: StateFlow<String?> = _transcribedDraftEvent.asStateFlow()

  private val _aiErrorMessage = MutableStateFlow<String?>(null)
  val aiErrorMessage: StateFlow<String?> = _aiErrorMessage.asStateFlow()

  private val _liveVoiceState = MutableStateFlow(LiveVoiceUiState())
  val liveVoiceState: StateFlow<LiveVoiceUiState> = _liveVoiceState.asStateFlow()

  private val _syncErrorMessage = MutableStateFlow<String?>(null)
  val syncErrorMessage: StateFlow<String?> = _syncErrorMessage.asStateFlow()

  private val _currentUser = MutableStateFlow<FirebaseUser?>(Firebase.auth.currentUser)
  val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

  private var cloudSyncJob: Job? = null
  private var profileSyncJob: Job? = null
  private var chatStreamJob: Job? = null
  private var activeObservedUid: String? = null

  private val _privacyReturnScreen = MutableStateFlow(MockupScreen.PROFILE_SETTINGS)
  val privacyReturnScreen: StateFlow<MockupScreen> = _privacyReturnScreen.asStateFlow()

  private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
    val user = auth.currentUser
    val previousUid = activeObservedUid
    _currentUser.value = user
    if (user != null) {
      if (repository.familyName.value.isBlank()) {
        val lastName = user.displayName?.trim()?.split(" ")?.lastOrNull()?.takeIf { it.isNotBlank() }
        val defaultFamily = if (lastName != null) "$lastName Family" else "My Family"
        repository.updateFamilyName(defaultFamily)
      }
      if (activeObservedUid != user.uid) {
        observeCloudData(user.uid)
      }
    } else {
      stopCloudListeners()
      if (previousUid != null) {
        _chatMessages.value = emptyList()
        geminiService.resetSession()
        viewModelScope.launch {
          stopLiveVoiceConversation()
          taskRepository.deleteCloudSyncedTasks()
        }
      }
    }
  }

  private val _currentScreen = MutableStateFlow(
    if (Firebase.auth.currentUser != null) MockupScreen.HOME else MockupScreen.WELCOME
  )
  val currentScreen: StateFlow<MockupScreen> = _currentScreen.asStateFlow()

  private val _taskFilter = MutableStateFlow(TaskFilterTab.ALL)
  val taskFilter: StateFlow<TaskFilterTab> = _taskFilter.asStateFlow()

  private val _documentFilter = MutableStateFlow(DocumentCategory.ALL)
  val documentFilter: StateFlow<DocumentCategory> = _documentFilter.asStateFlow()

  private val _notificationFilter = MutableStateFlow(NotificationCategory.ALL)
  val notificationFilter: StateFlow<NotificationCategory> = _notificationFilter.asStateFlow()

  private val _appointmentTab = MutableStateFlow(AppointmentTab.UPCOMING)
  val appointmentTab: StateFlow<AppointmentTab> = _appointmentTab.asStateFlow()

  private val _selectedCalendarDay = MutableStateFlow(java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH))
  val selectedCalendarDay: StateFlow<Int> = _selectedCalendarDay.asStateFlow()

  private val _showMoreSheet = MutableStateFlow(false)
  val showMoreSheet: StateFlow<Boolean> = _showMoreSheet.asStateFlow()

  init {
    Firebase.auth.addAuthStateListener(authStateListener)
    Firebase.auth.currentUser?.let { user ->
      if (activeObservedUid != user.uid) {
        observeCloudData(user.uid)
      }
    }
    viewModelScope.launch {
      val legacyAppointments = repository.appointments.value
      if (legacyAppointments.isNotEmpty() && !appointmentRepository.hasAnyAppointments()) {
        appointmentRepository.importLegacyAppointments(legacyAppointments)
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    stopCloudListeners()
    chatStreamJob?.cancel()
    audioRecorder.cancel()
    Firebase.auth.removeAuthStateListener(authStateListener)
    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
      geminiService.stopVoiceSession()
    }
  }

  private fun stopCloudListeners() {
    cloudSyncJob?.cancel()
    cloudSyncJob = null
    profileSyncJob?.cancel()
    profileSyncJob = null
    activeObservedUid = null
  }

  fun prepareSignOut() {
    stopCloudListeners()
  }

  fun dismissSyncError() {
    _syncErrorMessage.value = null
  }

  private fun observeCloudData(uid: String) {
    stopCloudListeners()
    activeObservedUid = uid

    cloudSyncJob = viewModelScope.launch {
      try {
        val unsynced = taskRepository.getUnsyncedTasks()
        unsynced.forEach { localEntity ->
          val saveResult = firestoreRepository.saveTask(
            CareTask(
              id = localEntity.id.toString(),
              title = localEntity.title,
              assignedToName = localEntity.assignedFamilyMember,
              relatedParent = localEntity.relatedParent,
              dueDate = localEntity.dueDate,
              priority = when (localEntity.priority.lowercase()) {
                "high" -> TaskPriority.HIGH
                "low" -> TaskPriority.LOW
                else -> TaskPriority.NORMAL
              },
              status = if (localEntity.status == "COMPLETED") TaskStatus.COMPLETED else TaskStatus.PENDING,
              notes = localEntity.notes
            )
          )
          saveResult.onSuccess { remoteId ->
            if (remoteId.isNotBlank()) {
              taskRepository.markTaskSynced(localEntity.id, remoteId)
            }
          }.onFailure { err ->
            _syncErrorMessage.value = friendlyFirestoreMessage(err, "Unable to upload offline task.")
          }
        }

        firestoreRepository.observeTasks().collect { cloudTasks ->
          taskRepository.syncFromCloud(cloudTasks)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Error observing Firestore tasks: ${e.message}", e)
        _syncErrorMessage.value = friendlyFirestoreMessage(e, "Failed to sync tasks from cloud.")
      }
    }

    profileSyncJob = viewModelScope.launch {
      try {
        firestoreRepository.observeUserProfile(uid).collect { cloudProfile ->
          if (cloudProfile != null) {
            repository.applyCloudProfile(
              cloudFamilyName = cloudProfile.familyName,
              cloudSelectedPlan = cloudProfile.selectedPlan,
              cloudMomCheckedIn = cloudProfile.momCheckedIn,
              cloudMomOption = cloudProfile.momOption,
              cloudMomLastUpdated = cloudProfile.momLastUpdated,
              cloudDadCheckedIn = cloudProfile.dadCheckedIn,
              cloudDadOption = cloudProfile.dadOption,
              cloudDadLastUpdated = cloudProfile.dadLastUpdated
            )
          } else {
            syncCurrentProfileToCloud(uid)
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Error observing cloud care profile: ${e.message}", e)
      }
    }
  }

  private fun syncCurrentProfileToCloud(uid: String? = Firebase.auth.currentUser?.uid) {
    val activeUid = uid ?: return
    viewModelScope.launch {
      val result = firestoreRepository.saveUserProfile(
        userId = activeUid,
        profile = CloudUserCareProfile(
          familyName = repository.familyName.value,
          selectedPlan = repository.selectedPlanName.value,
          momCheckedIn = repository.momCheckedIn.value,
          momOption = repository.momCheckInOption.value,
          momLastUpdated = repository.momLastUpdated.value,
          dadCheckedIn = repository.dadCheckedIn.value,
          dadOption = repository.dadCheckInOption.value,
          dadLastUpdated = repository.dadLastUpdated.value
        )
      )
      result.onFailure { err ->
        _syncErrorMessage.value = friendlyFirestoreMessage(err, "Failed to sync profile to cloud.")
      }
    }
  }

  fun navigateTo(screen: MockupScreen) {
    _currentScreen.value = screen
    _showMoreSheet.value = false
  }

  fun openPrivacyPolicy(from: MockupScreen) {
    _privacyReturnScreen.value = from
    _showMoreSheet.value = false
    _currentScreen.value = MockupScreen.PRIVACY_POLICY
  }

  fun closePrivacyPolicy() {
    _currentScreen.value = _privacyReturnScreen.value
  }

  fun setTaskFilter(filter: TaskFilterTab) {
    _taskFilter.value = filter
  }

  fun setDocumentFilter(filter: DocumentCategory) {
    _documentFilter.value = filter
  }

  fun setNotificationFilter(filter: NotificationCategory) {
    _notificationFilter.value = filter
  }

  fun setAppointmentTab(tab: AppointmentTab) {
    _appointmentTab.value = tab
  }

  fun setSelectedCalendarDay(day: Int) {
    _selectedCalendarDay.value = day
  }

  fun setShowMoreSheet(show: Boolean) {
    _showMoreSheet.value = show
  }

  fun setSelectedCheckInParent(parentName: String) {
    _selectedCheckInParent.value = parentName
  }

  fun updateFamilyName(newName: String) {
    repository.updateFamilyName(newName)
    syncCurrentProfileToCloud()
  }

  fun selectPlan(planName: String) {
    repository.selectPlan(planName)
    syncCurrentProfileToCloud()
  }

  fun addFamilyMember(name: String, role: MemberRole, city: String, phone: String) {
    repository.addFamilyMember(name, role, city, phone)
  }

  fun removeFamilyMember(memberId: String) {
    repository.removeFamilyMember(memberId)
  }

  fun submitParentCheckIn(parentName: String, option: CheckInOption, notes: String = "") {
    repository.submitParentCheckIn(parentName, option)
    viewModelScope.launch {
      healthCheckInRepository.recordCheckIn(
        parentName = parentName,
        option = option,
        notes = notes
      )
    }
    syncCurrentProfileToCloud()
    _currentScreen.value = MockupScreen.HOME
  }

  fun deleteCheckInLog(logId: String) {
    viewModelScope.launch {
      healthCheckInRepository.deleteCheckIn(logId)
    }
  }

  fun submitDadCheckIn(option: CheckInOption) {
    submitParentCheckIn(_selectedCheckInParent.value, option)
  }

  fun addTask(
    title: String,
    assignTo: String,
    relatedParent: String,
    dueDate: String,
    priority: TaskPriority,
    notes: String
  ) {
    val cleanTitle = title.trim()
    if (cleanTitle.isBlank()) return
    val cleanAssignee = assignTo.trim().ifBlank {
      currentUser.value?.displayName?.split(" ")?.firstOrNull() ?: "Me"
    }
    val cleanDueDate = dueDate.trim().ifBlank { "Today" }

    viewModelScope.launch {
      val newId = taskRepository.addTask(
        title = cleanTitle,
        assignedFamilyMember = cleanAssignee,
        dueDate = cleanDueDate,
        status = "PENDING",
        relatedParent = relatedParent.ifBlank { "Both" },
        priority = priority.label,
        notes = notes.trim()
      )

      repository.recordNotification(
        title = "New task added: $cleanTitle (Due $cleanDueDate)",
        category = NotificationCategory.TASKS,
        iconType = NotificationIconType.BELL
      )

      if (Firebase.auth.currentUser != null) {
        val saveResult = firestoreRepository.saveTask(
          CareTask(
            id = newId.toString(),
            title = cleanTitle,
            assignedToName = cleanAssignee,
            relatedParent = relatedParent.ifBlank { "Both" },
            dueDate = cleanDueDate,
            priority = priority,
            status = TaskStatus.PENDING,
            notes = notes.trim()
          )
        )
        saveResult.onSuccess { remoteId ->
          if (remoteId.isNotBlank()) {
            taskRepository.markTaskSynced(newId, remoteId)
          }
        }.onFailure { err ->
          _syncErrorMessage.value = friendlyFirestoreMessage(err, "Saved locally; cloud sync pending.")
        }
      }
    }
    _currentScreen.value = MockupScreen.TASKS
  }

  fun toggleTaskCompletion(taskId: String) {
    viewModelScope.launch {
      val existing = tasks.value.find { it.id == taskId }
      val remoteId = taskRepository.getRemoteTaskId(taskId)
      taskRepository.toggleTaskCompletion(taskId)

      if (existing != null) {
        val nowCompleted = existing.status != TaskStatus.COMPLETED
        if (nowCompleted) {
          repository.recordNotification(
            title = "Task completed: ${existing.title}",
            category = NotificationCategory.TASKS,
            iconType = NotificationIconType.CHECK
          )
        }
        if (Firebase.auth.currentUser != null) {
          firestoreRepository.updateTaskStatus(remoteId, nowCompleted).onFailure { err ->
            _syncErrorMessage.value = friendlyFirestoreMessage(err, "Failed to update task status in cloud.")
          }
        }
      }
    }
  }

  fun deleteTask(taskId: String) {
    viewModelScope.launch {
      val remoteId = taskRepository.getRemoteTaskId(taskId)
      taskRepository.deleteTaskByIdOrRemoteId(taskId)
      if (Firebase.auth.currentUser != null) {
        firestoreRepository.deleteTask(remoteId).onFailure { err ->
          _syncErrorMessage.value = friendlyFirestoreMessage(err, "Failed to delete task from cloud.")
        }
      }
    }
  }

  fun addAppointment(
    title: String,
    doctorOrClinic: String,
    dateTime: String,
    location: String,
    type: AppointmentType,
    relatedParent: String = "Both",
    notes: String = ""
  ) {
    val cleanTitle = title.trim()
    if (cleanTitle.isBlank()) return
    val cleanDoctor = doctorOrClinic.trim().ifBlank { "General Clinic" }
    val cleanDateTime = dateTime.trim().ifBlank { "Upcoming" }

    viewModelScope.launch {
      appointmentRepository.addAppointment(
        title = cleanTitle,
        doctorOrClinic = cleanDoctor,
        dateTimeDisplay = cleanDateTime,
        location = location.trim(),
        type = type,
        relatedParent = relatedParent.trim().ifBlank { "Both" },
        notes = notes.trim()
      )
      repository.recordNotification(
        title = "Appointment scheduled: $cleanTitle ($cleanDateTime)",
        category = NotificationCategory.APPOINTMENTS,
        iconType = NotificationIconType.CALENDAR
      )
    }
  }

  fun toggleAppointmentPast(appointmentId: String) {
    viewModelScope.launch {
      appointmentRepository.toggleAppointmentPast(appointmentId)
    }
  }

  fun deleteAppointment(appointmentId: String) {
    viewModelScope.launch {
      appointmentRepository.deleteAppointment(appointmentId)
    }
  }

  // --- Medication Schedule & Reminder Actions ---

  fun addMedication(
    name: String,
    dosage: String,
    relatedParent: String,
    frequency: MedicationFrequency,
    timeSlot: MedicationTimeSlot,
    hour: Int,
    minute: Int,
    reminderEnabled: Boolean,
    instructions: String = "",
    prescribedBy: String = "",
    stockRemaining: Int? = null
  ) {
    val cleanName = name.trim()
    val cleanDosage = dosage.trim()
    if (cleanName.isBlank() || cleanDosage.isBlank()) return

    viewModelScope.launch {
      val saved = medicationRepository.addMedication(
        name = cleanName,
        dosage = cleanDosage,
        relatedParent = relatedParent,
        frequency = frequency,
        timeSlot = timeSlot,
        hour = hour,
        minute = minute,
        reminderEnabled = reminderEnabled,
        instructions = instructions,
        prescribedBy = prescribedBy,
        stockRemaining = stockRemaining
      )
      if (saved.reminderEnabled) {
        reminderScheduler.scheduleReminder(saved)
      }
      repository.recordNotification(
        title = "Medication added for ${saved.relatedParent}: ${saved.name} (${saved.dosage}, ${saved.formattedTime})",
        category = NotificationCategory.MEDICATIONS,
        iconType = NotificationIconType.MEDICATION
      )
    }
  }

  fun updateMedication(medication: Medication) {
    if (medication.name.isBlank() || medication.dosage.isBlank()) return
    viewModelScope.launch {
      val updated = medicationRepository.updateMedication(medication)
      if (updated != null) {
        if (updated.isActive && updated.reminderEnabled && updated.frequency != MedicationFrequency.AS_NEEDED) {
          reminderScheduler.scheduleReminder(updated)
        } else {
          reminderScheduler.cancelReminder(updated.id)
        }
      }
    }
  }

  fun toggleMedicationReminder(medicationId: String, enabled: Boolean) {
    viewModelScope.launch {
      val updated = medicationRepository.toggleReminder(medicationId, enabled)
      if (updated != null) {
        if (updated.reminderEnabled) {
          reminderScheduler.scheduleReminder(updated)
        } else {
          reminderScheduler.cancelReminder(updated.id)
        }
      }
    }
  }

  fun deleteMedication(medicationId: String) {
    reminderScheduler.cancelReminder(medicationId)
    viewModelScope.launch {
      medicationRepository.deleteMedication(medicationId)
    }
  }

  fun markMedicationTaken(medication: Medication, parentName: String, notes: String = "") {
    viewModelScope.launch {
      val logged = medicationRepository.recordDose(
        medication = medication,
        parentName = parentName,
        status = MedicationDoseStatus.TAKEN,
        dateKey = todayDateKey,
        notes = notes
      )
      if (logged != null) {
        repository.recordNotification(
          title = "$parentName took ${medication.name} (${medication.dosage})",
          category = NotificationCategory.MEDICATIONS,
          iconType = NotificationIconType.CHECK
        )
      }
    }
  }

  fun markMedicationSkipped(medication: Medication, parentName: String, notes: String = "") {
    viewModelScope.launch {
      medicationRepository.recordDose(
        medication = medication,
        parentName = parentName,
        status = MedicationDoseStatus.SKIPPED,
        dateKey = todayDateKey,
        notes = notes
      )
    }
  }

  fun undoMedicationDose(medicationId: String, parentName: String) {
    viewModelScope.launch {
      medicationRepository.undoDose(
        medicationId = medicationId,
        parentName = parentName,
        dateKey = todayDateKey
      )
    }
  }

  // --- Emergency Contacts & Medical Info Card Actions ---

  fun saveMedicalProfile(profile: ParentMedicalProfile) {
    viewModelScope.launch {
      emergencyInfoRepository.saveMedicalProfile(profile)
      repository.recordNotification(
        title = "Updated medical info card for ${profile.parentName}",
        category = NotificationCategory.ALL,
        iconType = NotificationIconType.INFO
      )
    }
  }

  fun addEmergencyContact(
    name: String,
    relationship: String,
    phone: String,
    role: EmergencyContactRole,
    relatedParent: String,
    isPrimary: Boolean,
    notes: String = ""
  ) {
    if (name.isBlank() || phone.isBlank()) return
    viewModelScope.launch {
      val saved = emergencyInfoRepository.addEmergencyContact(
        name = name,
        relationship = relationship,
        phone = phone,
        role = role,
        relatedParent = relatedParent,
        isPrimary = isPrimary,
        notes = notes
      )
      repository.recordNotification(
        title = "Emergency contact added: ${saved.name} (${saved.relatedParent})",
        category = NotificationCategory.ALL,
        iconType = NotificationIconType.INFO
      )
    }
  }

  fun updateEmergencyContact(contact: EmergencyContact) {
    if (contact.name.isBlank() || contact.phone.isBlank()) return
    viewModelScope.launch {
      emergencyInfoRepository.updateEmergencyContact(contact)
    }
  }

  fun toggleEmergencyContactPrimary(contactId: String, isPrimary: Boolean) {
    viewModelScope.launch {
      emergencyInfoRepository.togglePrimaryContact(contactId, isPrimary)
    }
  }

  fun deleteEmergencyContact(contactId: String) {
    viewModelScope.launch {
      emergencyInfoRepository.deleteEmergencyContact(contactId)
    }
  }

  fun updateLocalEmergencyNumber(number: String) {
    repository.updateLocalEmergencyNumber(number)
  }

  fun addDocument(title: String, category: DocumentCategory, fileType: String, uriString: String = "") {
    repository.addDocument(title, category, fileType, uriString)
  }

  fun deleteDocument(documentId: String) {
    repository.deleteDocument(documentId)
  }

  fun clearNotifications() {
    repository.clearNotifications()
  }

  fun resetPersonalAccountData() {
    viewModelScope.launch {
      reminderScheduler.cancelAll(medications.value)
      localRepository.clearAllLocalCareData()
      repository.clearAllPersonalData()
      _chatMessages.value = emptyList()
      geminiService.resetSession()
    }
  }

  private fun buildPersonalFamilyContext(): String {
    val userDisplay = currentUser.value?.displayName ?: "Family Coordinator"
    val famName = familyName.value.ifBlank { "My Family" }
    val memberList = members.value
    val taskList = tasks.value
    val apptList = appointments.value
    val medList = medications.value.filter { it.isActive }
    val todayLogs = medicationLogs.value.filter { it.dateKey == todayDateKey }
    val profiles = medicalProfiles.value
    val eContacts = emergencyContacts.value
    val momState = if (momCheckedIn.value) "Checked in (${momCheckInOption.value?.label ?: "OK"}) at ${momLastUpdated.value}" else "Not checked in yet"
    val dadState = if (dadCheckedIn.value) "Checked in (${dadCheckInOption.value?.label ?: "OK"}) at ${dadLastUpdated.value}" else "Not checked in yet"

    return buildString {
      appendLine("Signed-in user: $userDisplay ($famName)")
      appendLine("Family Members (${memberList.size}): ${if (memberList.isEmpty()) "None added yet" else memberList.joinToString { "${it.name} (${it.role.title}, ${it.city})" }}")
      appendLine("Mom Check-in: $momState")
      appendLine("Dad Check-in: $dadState")
      val pending = taskList.filter { it.status == TaskStatus.PENDING }
      val completed = taskList.filter { it.status == TaskStatus.COMPLETED }
      appendLine("Pending Tasks (${pending.size}): ${if (pending.isEmpty()) "None" else pending.joinToString { "${it.title} (Assigned to ${it.assignedToName}, Due ${it.dueDate}, Priority ${it.priority.label})" }}")
      appendLine("Completed Tasks (${completed.size}): ${if (completed.isEmpty()) "None" else completed.joinToString { it.title }}")
      val upcoming = apptList.filter { !it.isPast }
      appendLine("Upcoming Appointments (${upcoming.size}): ${if (upcoming.isEmpty()) "None" else upcoming.joinToString { "${it.title} with ${it.doctorOrClinic} on ${it.dateTimeDisplay}" }}")
      appendLine("Active Medications (${medList.size}): ${if (medList.isEmpty()) "None" else medList.joinToString { "${it.name} ${it.dosage} for ${it.relatedParent} at ${it.formattedTime} (${it.frequency.label}${if (it.isLowStock) ", LOW STOCK: ${it.stockRemaining} left" else ""})" }}")
      val takenToday = todayLogs.count { it.status == MedicationDoseStatus.TAKEN }
      val scheduledToday = medList.filter { it.frequency != MedicationFrequency.AS_NEEDED }.sumOf { it.targetParents.size }
      appendLine("Medications Taken Today: $takenToday of $scheduledToday scheduled doses")
      profiles.filter { it.hasAnyInfo }.forEach { p ->
        val bits = buildList {
          if (p.bloodType.isNotBlank() && !p.bloodType.equals("Unknown", true)) add("Blood: ${p.bloodType}")
          if (p.allergies.isNotBlank()) add("Allergies: ${p.allergies}")
          if (p.conditions.isNotBlank()) add("Conditions: ${p.conditions}")
          if (p.primaryDoctorName.isNotBlank()) add("Doctor: ${p.primaryDoctorName}")
        }
        if (bits.isNotEmpty()) {
          appendLine("${p.parentName} Medical Card: ${bits.joinToString(", ")}")
        }
      }
      if (eContacts.isNotEmpty()) {
        appendLine("Emergency Contacts (${eContacts.size}): ${eContacts.take(5).joinToString { "${it.name} (${it.role.label}, ${it.relatedParent}${if (it.isPrimary) ", PRIMARY" else ""})" }}")
      }
    }
  }

  fun setSelectedAiTier(tier: AiModelTier) {
    _selectedAiTier.value = tier
  }

  fun dismissAiError() {
    _aiErrorMessage.value = null
  }

  fun consumeTranscribedDraft() {
    _transcribedDraftEvent.value = null
  }

  fun resetChatSession() {
    chatStreamJob?.cancel()
    _isChatLoading.value = false
    _chatMessages.value = emptyList()
    _aiErrorMessage.value = null
    geminiService.resetSession()
  }

  fun sendChatMessage(text: String) {
    val trimmed = text.trim()
    if (trimmed.isBlank()) return

    _aiErrorMessage.value = null
    val requestedTier = _selectedAiTier.value
    val resolvedTier = geminiService.resolveModelTier(trimmed, requestedTier)
    val badgeLabel = if (resolvedTier == AiModelTier.SEARCH_GROUNDED) {
      "${resolvedTier.modelId} • Web Search"
    } else {
      "${resolvedTier.modelId} • ${resolvedTier.label}"
    }

    val userMsg = ChatMessage(
      id = "u_${System.currentTimeMillis()}",
      isUser = true,
      text = trimmed
    )
    val assistantId = "a_${System.currentTimeMillis() + 1}"
    val placeholderMsg = ChatMessage(
      id = assistantId,
      isUser = false,
      text = "",
      modelBadge = badgeLabel
    )
    _chatMessages.value = _chatMessages.value + userMsg + placeholderMsg
    _isChatLoading.value = true

    chatStreamJob?.cancel()
    chatStreamJob = viewModelScope.launch {
      val contextSnapshot = buildPersonalFamilyContext()
      try {
        geminiService.sendMessageStream(
          prompt = trimmed,
          requestedTier = requestedTier,
          familyContext = contextSnapshot
        ).collect { update ->
          val activeBadge = if (update.modelTier == AiModelTier.SEARCH_GROUNDED) {
            "${update.modelTier.modelId} • Web Search"
          } else {
            "${update.modelTier.modelId} • ${update.modelTier.label}"
          }
          _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg.id == assistantId) {
              msg.copy(
                text = update.partialText,
                modelBadge = activeBadge,
                sources = update.sources
              )
            } else {
              msg
            }
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Gemini chat error: ${e.message}", e)
        val errMsg = e.localizedMessage ?: "Unable to reach the AI Care Assistant right now. Please try again."
        _aiErrorMessage.value = errMsg
        _chatMessages.value = _chatMessages.value.map { msg ->
          if (msg.id == assistantId) {
            msg.copy(
              text = errMsg,
              isError = true
            )
          } else {
            msg
          }
        }
      } finally {
        _isChatLoading.value = false
      }
    }
  }

  fun startAudioTranscription(context: Context) {
    _aiErrorMessage.value = null
    if (_liveVoiceState.value.status != VoiceConnectionStatus.IDLE) {
      viewModelScope.launch { stopLiveVoiceConversation() }
    }
    audioRecorder.startRecording(
      context = context,
      scope = viewModelScope,
      onMaxDurationReached = {
        stopAudioAndTranscribe()
      },
      onError = { err ->
        _aiErrorMessage.value = err
      }
    )
  }

  fun stopAudioAndTranscribe() {
    if (_isTranscribingAudio.value) return
    viewModelScope.launch {
      _isTranscribingAudio.value = true
      try {
        val wavBytes = audioRecorder.stopAndGetWavBytes()
        if (wavBytes == null) {
          _aiErrorMessage.value = "Recording was too short. Hold or speak for at least 1 second."
          return@launch
        }
        val result = geminiService.transcribeAudio(wavBytes, mimeType = "audio/wav")
        result.onSuccess { transcript ->
          _transcribedDraftEvent.value = transcript
        }.onFailure { err ->
          _aiErrorMessage.value = err.localizedMessage ?: "Audio transcription failed."
        }
      } finally {
        _isTranscribingAudio.value = false
      }
    }
  }

  fun cancelAudioTranscription() {
    audioRecorder.cancel()
    _isTranscribingAudio.value = false
  }

  fun startLiveVoiceConversation() {
    audioRecorder.cancel()
    _aiErrorMessage.value = null
    _liveVoiceState.value = LiveVoiceUiState(
      status = VoiceConnectionStatus.CONNECTING,
      statusMessage = "Connecting to Gemini Live (${"gemini-3.8-live"})..."
    )

    viewModelScope.launch {
      val contextSnapshot = buildPersonalFamilyContext()
      val result = geminiService.startVoiceSession(
        familyContext = contextSnapshot,
        onTranscript = { userSpeech, assistantSpeech ->
          val current = _liveVoiceState.value.transcripts.toMutableList()
          if (!userSpeech.isNullOrBlank()) {
            current.add(
              VoiceTranscriptEntry(
                id = "vu_${System.nanoTime()}",
                isUser = true,
                text = userSpeech.trim()
              )
            )
          }
          if (!assistantSpeech.isNullOrBlank()) {
            current.add(
              VoiceTranscriptEntry(
                id = "va_${System.nanoTime()}",
                isUser = false,
                text = assistantSpeech.trim()
              )
            )
          }
          _liveVoiceState.value = _liveVoiceState.value.copy(
            transcripts = current.takeLast(12)
          )
        },
        onGoAway = { reason ->
          _liveVoiceState.value = _liveVoiceState.value.copy(
            status = VoiceConnectionStatus.IDLE,
            statusMessage = reason
          )
        }
      )

      result.onSuccess {
        _liveVoiceState.value = _liveVoiceState.value.copy(
          status = VoiceConnectionStatus.ACTIVE,
          statusMessage = "Connected • Speak naturally about family care"
        )
      }.onFailure { err ->
        val message = err.localizedMessage ?: "Could not start voice conversation."
        _aiErrorMessage.value = message
        _liveVoiceState.value = LiveVoiceUiState(
          status = VoiceConnectionStatus.ERROR,
          statusMessage = "Connection failed",
          errorMessage = message
        )
      }
    }
  }

  fun stopLiveVoiceConversation() {
    viewModelScope.launch {
      geminiService.stopVoiceSession()
      _liveVoiceState.value = _liveVoiceState.value.copy(
        status = VoiceConnectionStatus.IDLE,
        statusMessage = ""
      )
    }
  }
}
