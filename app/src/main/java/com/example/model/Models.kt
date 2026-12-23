package com.example.model

enum class MockupScreen {
  WELCOME,           // 1. Welcome Screen
  ONBOARDING_1,      // 2. Keep Everyone in the Loop
  ONBOARDING_2,      // 3. Simple Check-ins for Parents
  ONBOARDING_3,      // 4. Never Miss an Important Date
  HOME,              // 5. Dashboard / Home
  TASKS,             // 6. Tasks list
  ADD_TASK,          // 7. Add Task
  APPOINTMENTS,      // 8. Appointments & calendar
  FAMILY_CHECKIN,    // 9. Family Check-in
  AI_ASSISTANT,      // 10. AI Assistant
  DOCUMENTS,         // 11. Documents
  NOTIFICATIONS,     // 12. Notifications
  PROFILE_SETTINGS,  // 13. Profile & Settings
  SUBSCRIPTION_PLANS,// 14. Subscription Plans
  SUCCESS_ALL_SET,   // 15. You're all set!
  FAMILY_MEMBERS,    // Family Members detail
  TASK_ENTRY,        // Task Entry Screen
  PRIVACY_POLICY,    // Privacy Policy Screen
  MEDICATIONS,       // Medication Schedule & Reminders
  EMERGENCY_INFO     // Emergency Contacts & Medical Info Cards
}

enum class MemberRole(val title: String) {
  MOTHER("Mother"),
  FATHER("Father"),
  SON_COORDINATOR("Coordinator"),
  DAUGHTER_COORDINATOR("Coordinator"),
  RELATIVE("Caregiver")
}

data class FamilyMember(
  val id: String,
  val name: String,
  val role: MemberRole,
  val city: String,
  val phone: String,
  val avatarInitials: String,
  val isParent: Boolean = false,
  val isActive: Boolean = true
)

enum class TaskPriority(val label: String) {
  LOW("Low"),
  NORMAL("Normal"),
  HIGH("High")
}

enum class TaskStatus {
  PENDING,
  COMPLETED
}

enum class TaskFilterTab(val label: String) {
  ALL("All"),
  PENDING("Pending"),
  COMPLETED("Completed"),
  MY_TASKS("My Tasks")
}

data class CareTask(
  val id: String,
  val title: String,
  val assignedToName: String,
  val relatedParent: String,
  val dueDate: String,
  val priority: TaskPriority = TaskPriority.NORMAL,
  val status: TaskStatus = TaskStatus.PENDING,
  val notes: String = ""
)

enum class AppointmentType(val label: String) {
  DOCTOR("Doctor"),
  LAB("Lab Test"),
  DENTAL("Dental"),
  GENERAL("General")
}

data class CareAppointment(
  val id: String,
  val title: String,
  val doctorOrClinic: String,
  val dateTimeDisplay: String,
  val location: String = "",
  val appointmentType: AppointmentType = AppointmentType.DOCTOR,
  val relatedParent: String = "Both",
  val notes: String = "",
  val isPast: Boolean = false
)

enum class CheckInOption(val label: String, val emoji: String) {
  DOING_GOOD("I'm doing good 😊", "😊"),
  PLEASE_CALL_ME("Please call me 📞", "📞"),
  NEED_HELP("I need help ⚠️", "⚠️")
}

data class HealthCheckInLog(
  val id: String,
  val parentName: String,
  val option: CheckInOption,
  val timestampDisplay: String,
  val notes: String = "",
  val recordedAtMillis: Long = System.currentTimeMillis()
)

enum class DocumentCategory(val label: String) {
  ALL("All"),
  MEDICAL("Medical"),
  INSURANCE("Insurance")
}

data class CareDocument(
  val id: String,
  val title: String,
  val dateDisplay: String,
  val category: DocumentCategory,
  val fileType: String,
  val uriString: String = ""
)

enum class NotificationCategory(val label: String) {
  ALL("All"),
  TASKS("Tasks"),
  APPOINTMENTS("Appointments"),
  MEDICATIONS("Medications")
}

enum class NotificationIconType {
  BELL,
  CALENDAR,
  CHECK,
  INFO,
  MEDICATION
}

data class CareNotification(
  val id: String,
  val title: String,
  val timeDisplay: String,
  val category: NotificationCategory,
  val iconType: NotificationIconType
)

data class SubscriptionPlan(
  val name: String,
  val price: String,
  val billingPeriod: String = "month",
  val features: List<String>,
  val isCurrent: Boolean = false,
  val buttonText: String = "Select Plan",
  val isHighlighted: Boolean = false
)

enum class AiModelTier(val label: String, val modelId: String, val description: String) {
  AUTO("Auto", "auto", "Smart model routing"),
  SEARCH_GROUNDED("Web Search", "gemini-4-hydrogen", "Live Google Search data"),
  DEEP_REASONING("Deep Reason", "gemini-4-carbon", "Complex planning & analysis"),
  COMPLEX_INTERACTIVE("Interactive", "gemini-4-argon", "Detailed step-by-step guidance"),
  GENERAL("General", "gemini-4-hydrogen", "Everyday family care summaries"),
  FAST("Fast", "gemini-3.1-flash-lite", "Quick brief answers")
}

data class GroundingSource(
  val title: String,
  val uri: String,
  val domain: String = ""
)

data class ChatMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
  val timestamp: String = "Just now",
  val modelBadge: String? = null,
  val sources: List<GroundingSource> = emptyList(),
  val isError: Boolean = false
)

enum class VoiceConnectionStatus {
  IDLE,
  CONNECTING,
  ACTIVE,
  ERROR
}

data class VoiceTranscriptEntry(
  val id: String,
  val isUser: Boolean,
  val text: String
)

data class LiveVoiceUiState(
  val status: VoiceConnectionStatus = VoiceConnectionStatus.IDLE,
  val statusMessage: String = "",
  val transcripts: List<VoiceTranscriptEntry> = emptyList(),
  val errorMessage: String? = null
)

enum class MedicationTimeSlot(
  val label: String,
  val emoji: String,
  val defaultHour: Int,
  val defaultMinute: Int
) {
  MORNING("Morning", "🌅", 8, 0),
  AFTERNOON("Afternoon", "☀️", 13, 0),
  EVENING("Evening", "🌆", 18, 0),
  BEDTIME("Bedtime", "🌙", 21, 30)
}

enum class MedicationFrequency(val label: String) {
  DAILY("Once Daily"),
  TWICE_DAILY("Twice Daily"),
  THREE_TIMES_DAILY("3x Daily"),
  WEEKLY("Weekly"),
  AS_NEEDED("As Needed")
}

enum class MedicationDoseStatus(val label: String) {
  TAKEN("Taken"),
  SKIPPED("Skipped")
}

data class Medication(
  val id: String,
  val name: String,
  val dosage: String,
  val relatedParent: String = "Mom", // "Mom", "Dad", or "Both"
  val frequency: MedicationFrequency = MedicationFrequency.DAILY,
  val timeSlot: MedicationTimeSlot = MedicationTimeSlot.MORNING,
  val hour: Int = MedicationTimeSlot.MORNING.defaultHour,
  val minute: Int = MedicationTimeSlot.MORNING.defaultMinute,
  val reminderEnabled: Boolean = true,
  val instructions: String = "",
  val prescribedBy: String = "",
  val stockRemaining: Int? = null,
  val isActive: Boolean = true,
  val createdAt: Long = System.currentTimeMillis()
) {
  val formattedTime: String
    get() {
      val amPm = if (hour >= 12) "PM" else "AM"
      val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
      }
      return String.format(java.util.Locale.getDefault(), "%d:%02d %s", displayHour, minute, amPm)
    }

  val targetParents: List<String>
    get() = if (relatedParent.equals("Both", ignoreCase = true)) {
      listOf("Mom", "Dad")
    } else {
      listOf(relatedParent)
    }

  val isLowStock: Boolean
    get() = stockRemaining != null && stockRemaining <= 5
}

data class MedicationLog(
  val id: String,
  val medicationId: String,
  val medicationName: String,
  val dosage: String,
  val parentName: String,
  val dateKey: String, // "yyyy-MM-dd"
  val status: MedicationDoseStatus = MedicationDoseStatus.TAKEN,
  val takenAtMillis: Long = System.currentTimeMillis(),
  val timestampDisplay: String,
  val notes: String = ""
)

enum class EmergencyContactRole(val label: String, val emoji: String) {
  FAMILY("Family", "👨‍👩‍👧"),
  PRIMARY_CARE("Doctor", "🩺"),
  SPECIALIST("Specialist", "🏥"),
  PHARMACY("Pharmacy", "💊"),
  NEIGHBOR("Neighbor", "🏡"),
  AMBULANCE("Emergency", "🚑"),
  OTHER("Other", "📞")
}

data class EmergencyContact(
  val id: String,
  val name: String,
  val relationship: String,
  val phone: String,
  val role: EmergencyContactRole = EmergencyContactRole.FAMILY,
  val relatedParent: String = "Both", // "Mom", "Dad", or "Both"
  val isPrimary: Boolean = false,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis()
)

data class ParentMedicalProfile(
  val parentName: String, // "Mom" or "Dad"
  val fullName: String = "",
  val dateOfBirth: String = "",
  val bloodType: String = "Unknown",
  val allergies: String = "",
  val conditions: String = "",
  val insuranceProvider: String = "",
  val insurancePolicyId: String = "",
  val preferredHospital: String = "",
  val primaryDoctorName: String = "",
  val primaryDoctorPhone: String = "",
  val pharmacyName: String = "",
  val pharmacyPhone: String = "",
  val emergencyNotes: String = "",
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val updatedAtDisplay: String = ""
) {
  val hasAnyInfo: Boolean
    get() = fullName.isNotBlank() ||
      dateOfBirth.isNotBlank() ||
      (bloodType.isNotBlank() && !bloodType.equals("Unknown", ignoreCase = true)) ||
      allergies.isNotBlank() ||
      conditions.isNotBlank() ||
      insuranceProvider.isNotBlank() ||
      insurancePolicyId.isNotBlank() ||
      preferredHospital.isNotBlank() ||
      primaryDoctorName.isNotBlank() ||
      primaryDoctorPhone.isNotBlank() ||
      pharmacyName.isNotBlank() ||
      pharmacyPhone.isNotBlank() ||
      emergencyNotes.isNotBlank()
}


