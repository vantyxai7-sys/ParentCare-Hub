package com.example.data

import android.content.Context
import com.example.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ParentCareRepository(context: Context? = null) {

  private val prefs = context?.applicationContext?.getSharedPreferences(
    "parentcare_personal_prefs",
    Context.MODE_PRIVATE
  )

  private val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

  private val memberListType = Types.newParameterizedType(List::class.java, FamilyMember::class.java)
  private val memberAdapter = moshi.adapter<List<FamilyMember>>(memberListType)

  private val appointmentListType = Types.newParameterizedType(List::class.java, CareAppointment::class.java)
  private val appointmentAdapter = moshi.adapter<List<CareAppointment>>(appointmentListType)

  private val documentListType = Types.newParameterizedType(List::class.java, CareDocument::class.java)
  private val documentAdapter = moshi.adapter<List<CareDocument>>(documentListType)

  private val notificationListType = Types.newParameterizedType(List::class.java, CareNotification::class.java)
  private val notificationAdapter = moshi.adapter<List<CareNotification>>(notificationListType)

  private val _familyName = MutableStateFlow(prefs?.getString("family_name", "") ?: "")
  val familyName: StateFlow<String> = _familyName.asStateFlow()

  private val _selectedPlanName = MutableStateFlow(prefs?.getString("selected_plan", "Free") ?: "Free")
  val selectedPlanName: StateFlow<String> = _selectedPlanName.asStateFlow()

  private val _localEmergencyNumber = MutableStateFlow(prefs?.getString("local_emergency_number", "") ?: "")
  val localEmergencyNumber: StateFlow<String> = _localEmergencyNumber.asStateFlow()

  private val _members = MutableStateFlow<List<FamilyMember>>(loadMembers())
  val members: StateFlow<List<FamilyMember>> = _members.asStateFlow()

  private val _momCheckedIn = MutableStateFlow(prefs?.getBoolean("mom_checked_in", false) ?: false)
  val momCheckedIn: StateFlow<Boolean> = _momCheckedIn.asStateFlow()

  private val _momCheckInOption = MutableStateFlow<CheckInOption?>(
    prefs?.getString("mom_option", null)?.let { runCatching { CheckInOption.valueOf(it) }.getOrNull() }
  )
  val momCheckInOption: StateFlow<CheckInOption?> = _momCheckInOption.asStateFlow()

  private val _momLastUpdated = MutableStateFlow(prefs?.getString("mom_last_updated", "No check-in yet") ?: "No check-in yet")
  val momLastUpdated: StateFlow<String> = _momLastUpdated.asStateFlow()

  private val _dadCheckedIn = MutableStateFlow(prefs?.getBoolean("dad_checked_in", false) ?: false)
  val dadCheckedIn: StateFlow<Boolean> = _dadCheckedIn.asStateFlow()

  private val _dadCheckInOption = MutableStateFlow<CheckInOption?>(
    prefs?.getString("dad_option", null)?.let { runCatching { CheckInOption.valueOf(it) }.getOrNull() }
  )
  val dadCheckInOption: StateFlow<CheckInOption?> = _dadCheckInOption.asStateFlow()

  private val _dadLastUpdated = MutableStateFlow(prefs?.getString("dad_last_updated", "No check-in yet") ?: "No check-in yet")
  val dadLastUpdated: StateFlow<String> = _dadLastUpdated.asStateFlow()

  private val _tasks = MutableStateFlow<List<CareTask>>(emptyList())
  val tasks: StateFlow<List<CareTask>> = _tasks.asStateFlow()

  private val _appointments = MutableStateFlow<List<CareAppointment>>(loadAppointments())
  val appointments: StateFlow<List<CareAppointment>> = _appointments.asStateFlow()

  private val _documents = MutableStateFlow<List<CareDocument>>(loadDocuments())
  val documents: StateFlow<List<CareDocument>> = _documents.asStateFlow()

  private val _notifications = MutableStateFlow<List<CareNotification>>(loadNotifications())
  val notifications: StateFlow<List<CareNotification>> = _notifications.asStateFlow()

  val subscriptionPlans = listOf(
    SubscriptionPlan(
      name = "Free",
      price = "$0",
      billingPeriod = "free in v1.0",
      features = listOf("Up to 2 Parents", "Family Task Sync", "Daily Check-ins"),
      isCurrent = true,
      buttonText = "Included Free",
      isHighlighted = false
    ),
    SubscriptionPlan(
      name = "Family Plus",
      price = "$0",
      billingPeriod = "free in v1.0",
      features = listOf("Unlimited Members", "AI Care Assistant", "Document Vault"),
      isCurrent = false,
      buttonText = "Select Mode",
      isHighlighted = true
    ),
    SubscriptionPlan(
      name = "Family Pro",
      price = "$0",
      billingPeriod = "free in v1.0",
      features = listOf("All Plus Features", "Priority Care Alerts", "Shared Calendar"),
      isCurrent = false,
      buttonText = "Select Mode",
      isHighlighted = false
    )
  )

  private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
  val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

  private fun currentTimestampDisplay(): String {
    val sdf = SimpleDateFormat("MMM d • h:mm a", Locale.getDefault())
    return sdf.format(Date())
  }

  private fun loadMembers(): List<FamilyMember> {
    val raw = prefs?.getString("members_json", null) ?: return emptyList()
    return runCatching { memberAdapter.fromJson(raw) ?: emptyList() }.getOrDefault(emptyList())
  }

  private fun saveMembers(list: List<FamilyMember>) {
    prefs?.edit()?.putString("members_json", memberAdapter.toJson(list))?.apply()
  }

  private fun loadAppointments(): List<CareAppointment> {
    val raw = prefs?.getString("appointments_json", null) ?: return emptyList()
    return runCatching { appointmentAdapter.fromJson(raw) ?: emptyList() }.getOrDefault(emptyList())
  }

  private fun saveAppointments(list: List<CareAppointment>) {
    prefs?.edit()?.putString("appointments_json", appointmentAdapter.toJson(list))?.apply()
  }

  private fun loadDocuments(): List<CareDocument> {
    val raw = prefs?.getString("documents_json", null) ?: return emptyList()
    return runCatching { documentAdapter.fromJson(raw) ?: emptyList() }.getOrDefault(emptyList())
  }

  private fun saveDocuments(list: List<CareDocument>) {
    prefs?.edit()?.putString("documents_json", documentAdapter.toJson(list))?.apply()
  }

  private fun loadNotifications(): List<CareNotification> {
    val raw = prefs?.getString("notifications_json", null) ?: return emptyList()
    return runCatching { notificationAdapter.fromJson(raw) ?: emptyList() }.getOrDefault(emptyList())
  }

  private fun saveNotifications(list: List<CareNotification>) {
    prefs?.edit()?.putString("notifications_json", notificationAdapter.toJson(list))?.apply()
  }

  fun updateFamilyName(name: String) {
    val trimmed = name.trim()
    _familyName.value = trimmed
    prefs?.edit()?.putString("family_name", trimmed)?.apply()
  }

  fun selectPlan(planName: String) {
    _selectedPlanName.value = planName
    prefs?.edit()?.putString("selected_plan", planName)?.apply()
  }

  fun addFamilyMember(name: String, role: MemberRole, city: String, phone: String) {
    val trimmedName = name.trim()
    if (trimmedName.isBlank()) return
    val newMember = FamilyMember(
      id = "m_${java.util.UUID.randomUUID()}",
      name = trimmedName,
      role = role,
      city = city.trim().ifBlank { "Not specified" },
      phone = phone.trim().ifBlank { "No phone listed" },
      avatarInitials = trimmedName.take(1).uppercase(),
      isParent = role == MemberRole.MOTHER || role == MemberRole.FATHER,
      isActive = true
    )
    val updated = _members.value + newMember
    _members.value = updated
    saveMembers(updated)
    recordNotification(
      title = "$trimmedName joined your family circle",
      category = NotificationCategory.ALL,
      iconType = NotificationIconType.INFO
    )
  }

  fun removeFamilyMember(memberId: String) {
    val updated = _members.value.filterNot { it.id == memberId }
    _members.value = updated
    saveMembers(updated)
  }

  fun submitParentCheckIn(parentName: String, option: CheckInOption) {
    val timeStr = currentTimestampDisplay()
    if (parentName.equals("Mom", ignoreCase = true)) {
      _momCheckInOption.value = option
      _momCheckedIn.value = true
      _momLastUpdated.value = timeStr
      prefs?.edit()
        ?.putBoolean("mom_checked_in", true)
        ?.putString("mom_option", option.name)
        ?.putString("mom_last_updated", timeStr)
        ?.apply()
    } else {
      _dadCheckInOption.value = option
      _dadCheckedIn.value = true
      _dadLastUpdated.value = timeStr
      prefs?.edit()
        ?.putBoolean("dad_checked_in", true)
        ?.putString("dad_option", option.name)
        ?.putString("dad_last_updated", timeStr)
        ?.apply()
    }
    recordNotification(
      title = "$parentName check-in: ${option.label}",
      category = NotificationCategory.ALL,
      iconType = NotificationIconType.CHECK
    )
  }

  fun submitDadCheckIn(option: CheckInOption) {
    submitParentCheckIn("Dad", option)
  }

  fun applyCloudProfile(
    cloudFamilyName: String,
    cloudSelectedPlan: String,
    cloudMomCheckedIn: Boolean,
    cloudMomOption: CheckInOption?,
    cloudMomLastUpdated: String,
    cloudDadCheckedIn: Boolean,
    cloudDadOption: CheckInOption?,
    cloudDadLastUpdated: String
  ) {
    if (cloudFamilyName.isNotBlank() && _familyName.value != cloudFamilyName) {
      updateFamilyName(cloudFamilyName)
    }
    if (cloudSelectedPlan.isNotBlank() && _selectedPlanName.value != cloudSelectedPlan) {
      selectPlan(cloudSelectedPlan)
    }
    if (cloudMomCheckedIn && cloudMomOption != null) {
      _momCheckedIn.value = true
      _momCheckInOption.value = cloudMomOption
      _momLastUpdated.value = cloudMomLastUpdated
      prefs?.edit()
        ?.putBoolean("mom_checked_in", true)
        ?.putString("mom_option", cloudMomOption.name)
        ?.putString("mom_last_updated", cloudMomLastUpdated)
        ?.apply()
    }
    if (cloudDadCheckedIn && cloudDadOption != null) {
      _dadCheckedIn.value = true
      _dadCheckInOption.value = cloudDadOption
      _dadLastUpdated.value = cloudDadLastUpdated
      prefs?.edit()
        ?.putBoolean("dad_checked_in", true)
        ?.putString("dad_option", cloudDadOption.name)
        ?.putString("dad_last_updated", cloudDadLastUpdated)
        ?.apply()
    }
  }

  fun addAppointment(
    title: String,
    doctorOrClinic: String,
    dateTime: String,
    location: String,
    type: AppointmentType
  ) {
    val newAppt = CareAppointment(
      id = "a_${java.util.UUID.randomUUID()}",
      title = title.trim(),
      doctorOrClinic = doctorOrClinic.trim(),
      dateTimeDisplay = dateTime.trim(),
      location = location.trim(),
      appointmentType = type,
      isPast = false
    )
    val updated = listOf(newAppt) + _appointments.value
    _appointments.value = updated
    saveAppointments(updated)
    recordNotification(
      title = "Appointment scheduled: ${newAppt.title} (${newAppt.dateTimeDisplay})",
      category = NotificationCategory.APPOINTMENTS,
      iconType = NotificationIconType.CALENDAR
    )
  }

  fun toggleAppointmentPast(appointmentId: String) {
    val updated = _appointments.value.map { appt ->
      if (appt.id == appointmentId) appt.copy(isPast = !appt.isPast) else appt
    }
    _appointments.value = updated
    saveAppointments(updated)
  }

  fun deleteAppointment(appointmentId: String) {
    val updated = _appointments.value.filterNot { it.id == appointmentId }
    _appointments.value = updated
    saveAppointments(updated)
  }

  fun addDocument(title: String, category: DocumentCategory, fileType: String, uriString: String = "") {
    val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
    val newDoc = CareDocument(
      id = "d_${java.util.UUID.randomUUID()}",
      title = title.trim(),
      dateDisplay = "$dateStr • $fileType",
      category = category,
      fileType = fileType,
      uriString = uriString
    )
    val updated = listOf(newDoc) + _documents.value
    _documents.value = updated
    saveDocuments(updated)
    recordNotification(
      title = "Document added: ${newDoc.title}",
      category = NotificationCategory.ALL,
      iconType = NotificationIconType.INFO
    )
  }

  fun deleteDocument(documentId: String) {
    val updated = _documents.value.filterNot { it.id == documentId }
    _documents.value = updated
    saveDocuments(updated)
  }

  fun recordNotification(
    title: String,
    category: NotificationCategory,
    iconType: NotificationIconType
  ) {
    val newNotif = CareNotification(
      id = "n_${java.util.UUID.randomUUID()}",
      title = title,
      timeDisplay = currentTimestampDisplay(),
      category = category,
      iconType = iconType
    )
    val updated = listOf(newNotif) + _notifications.value
    _notifications.value = updated
    saveNotifications(updated)
  }

  fun clearNotifications() {
    _notifications.value = emptyList()
    saveNotifications(emptyList())
  }

  fun updateLocalEmergencyNumber(number: String) {
    val cleaned = number.trim()
    _localEmergencyNumber.value = cleaned
    prefs?.edit()?.putString("local_emergency_number", cleaned)?.apply()
  }

  fun clearAllPersonalData() {
    prefs?.edit()?.clear()?.apply()
    _familyName.value = ""
    _selectedPlanName.value = "Free"
    _localEmergencyNumber.value = ""
    _members.value = emptyList()
    _momCheckedIn.value = false
    _momCheckInOption.value = null
    _momLastUpdated.value = "No check-in yet"
    _dadCheckedIn.value = false
    _dadCheckInOption.value = null
    _dadLastUpdated.value = "No check-in yet"
    _appointments.value = emptyList()
    _documents.value = emptyList()
    _notifications.value = emptyList()
    _chatMessages.value = emptyList()
  }
}
