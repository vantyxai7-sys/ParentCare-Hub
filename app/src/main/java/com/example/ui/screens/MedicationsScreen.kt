package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.*
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun MedicationsScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val medications by viewModel.medications.collectAsStateWithLifecycle()
  val medicationLogs by viewModel.medicationLogs.collectAsStateWithLifecycle()
  val todayKey = viewModel.todayDateKey

  var selectedParentFilter by remember { mutableStateOf("All") }
  var showFormDialog by remember { mutableStateOf(false) }
  var editingMedication by remember { mutableStateOf<Medication?>(null) }
  var medicationToDelete by remember { mutableStateOf<Medication?>(null) }

  var hasNotificationPermission by remember {
    mutableStateOf(
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
      } else {
        true
      }
    )
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasNotificationPermission = granted
    if (!granted) {
      Toast.makeText(
        context,
        "Enable notifications in Settings to receive medication alerts.",
        Toast.LENGTH_LONG
      ).show()
    }
  }

  val requestNotificationPermissionIfNeeded: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
      permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val filteredMedications = remember(medications, selectedParentFilter) {
    medications.filter { med ->
      selectedParentFilter == "All" ||
        med.relatedParent.equals("Both", ignoreCase = true) ||
        med.relatedParent.equals(selectedParentFilter, ignoreCase = true)
    }
  }

  val todayLogs = remember(medicationLogs, todayKey) {
    medicationLogs.filter { it.dateKey == todayKey }
  }

  val groupedMedications = remember(filteredMedications) {
    MedicationTimeSlot.values().mapNotNull { slot ->
      val medsInSlot = filteredMedications
        .filter { it.timeSlot == slot }
        .sortedWith(compareBy<Medication>({ it.hour }, { it.minute }, { it.name.lowercase() }))
      if (medsInSlot.isEmpty()) null else slot to medsInSlot
    }
  }

  val (takenTodayCount, totalScheduledCount) = remember(filteredMedications, todayLogs, selectedParentFilter) {
    var scheduled = 0
    var taken = 0
    filteredMedications.filter { it.isActive && it.frequency != MedicationFrequency.AS_NEEDED }.forEach { med ->
      val parentsToCount = if (selectedParentFilter == "All") {
        med.targetParents
      } else {
        listOf(selectedParentFilter)
      }
      parentsToCount.forEach { parentName ->
        scheduled++
        val logged = todayLogs.any {
          it.medicationId == med.id &&
            it.parentName.equals(parentName, ignoreCase = true) &&
            it.status == MedicationDoseStatus.TAKEN
        }
        if (logged) taken++
      }
    }
    taken to scheduled
  }

  val lowStockMeds = remember(filteredMedications) {
    filteredMedications.filter { it.isActive && it.isLowStock }
  }

  val filteredHistory = remember(medicationLogs, selectedParentFilter) {
    medicationLogs
      .filter { selectedParentFilter == "All" || it.parentName.equals(selectedParentFilter, ignoreCase = true) }
      .take(12)
  }

  val hasReminderEnabled = remember(medications) {
    medications.any { it.isActive && it.reminderEnabled && it.frequency != MedicationFrequency.AS_NEEDED }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(AppBg)
      .navigationBarsPadding(),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .padding(horizontal = 18.dp)
    ) {
      // Header Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        IconButton(
          onClick = { viewModel.navigateTo(MockupScreen.HOME) },
          modifier = Modifier
            .size(48.dp)
            .testTag("medications_back_btn")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = TextDark
          )
        }

        Text(
          text = "Medications",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark,
          modifier = Modifier.testTag("medications_title")
        )

        IconButton(
          onClick = {
            editingMedication = null
            showFormDialog = true
          },
          modifier = Modifier
            .size(48.dp)
            .testTag("medications_add_btn")
        ) {
          Icon(
            imageVector = Icons.Default.AddCircle,
            contentDescription = "Add medication",
            tint = AppTeal,
            modifier = Modifier.size(28.dp)
          )
        }
      }

      // Parent Switcher Chips
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf("All", "Mom", "Dad").forEach { option ->
          val isSelected = selectedParentFilter == option
          val count = medications.count { med ->
            option == "All" ||
              med.relatedParent.equals("Both", ignoreCase = true) ||
              med.relatedParent.equals(option, ignoreCase = true)
          }
          Surface(
            color = if (isSelected) AppTealContainer else Color.White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, if (isSelected) AppTeal else AppBorder),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(20.dp))
              .clickable { selectedParentFilter = option }
              .testTag("med_filter_${option.lowercase()}")
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
              Text(
                text = when (option) {
                  "Mom" -> "Mom ($count)"
                  "Dad" -> "Dad ($count)"
                  else -> "All ($count)"
                },
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) OnAppTealContainer else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      LazyColumn(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 28.dp)
      ) {
        // Notification Permission Banner (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission && hasReminderEnabled) {
          item {
            Surface(
              color = AmberBadgeBg,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, AmberBadgeText.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.NotificationsOff,
                  contentDescription = null,
                  tint = AmberBadgeText,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "Allow notifications so medication reminders can alert you on time.",
                  fontSize = 12.sp,
                  color = TextDark,
                  modifier = Modifier.weight(1f)
                )
                TextButton(
                  onClick = requestNotificationPermissionIfNeeded,
                  modifier = Modifier.heightIn(min = 48.dp)
                ) {
                  Text("Allow", fontWeight = FontWeight.Bold, color = AppTealDark, fontSize = 12.sp)
                }
              }
            }
          }
        }

        // Daily Adherence Summary Card
        if (filteredMedications.isNotEmpty()) {
          item {
            val progress = if (totalScheduledCount > 0) {
              takenTodayCount.toFloat() / totalScheduledCount.toFloat()
            } else {
              0f
            }
            Surface(
              color = Color.White,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, AppBorder),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("medications_progress_card")
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Today's Adherence",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                  )
                  Surface(
                    color = if (totalScheduledCount > 0 && takenTodayCount == totalScheduledCount) {
                      GreenBadgeBg
                    } else {
                      AppTealContainer
                    },
                    shape = RoundedCornerShape(10.dp)
                  ) {
                    Text(
                      text = if (totalScheduledCount == 0) {
                        "As Needed"
                      } else {
                        "$takenTodayCount of $totalScheduledCount taken"
                      },
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = if (totalScheduledCount > 0 && takenTodayCount == totalScheduledCount) {
                        GreenBadgeText
                      } else {
                        OnAppTealContainer
                      },
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                  }
                }

                if (totalScheduledCount > 0) {
                  LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    color = AppTeal,
                    trackColor = AppSurfaceVariant,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(8.dp)
                      .clip(RoundedCornerShape(4.dp))
                  )
                }

                if (lowStockMeds.isNotEmpty()) {
                  Surface(
                    color = RedAttentionBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = RedAttentionText,
                        modifier = Modifier.size(16.dp)
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Low stock: " + lowStockMeds.joinToString { "${it.name} (${it.stockRemaining} left)" },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = RedAttentionText
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // Empty State
        if (filteredMedications.isEmpty()) {
          item {
            Surface(
              color = Color.White,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, AppBorder),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Box(
                  modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AppTealContainer),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = null,
                    tint = AppTeal,
                    modifier = Modifier.size(28.dp)
                  )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                  text = if (selectedParentFilter == "All") {
                    "No medications scheduled yet"
                  } else {
                    "No medications for $selectedParentFilter yet"
                  },
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold,
                  color = TextDark,
                  textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Add Mom's and Dad's daily prescriptions, vitamins, and reminder times to track doses offline.",
                  fontSize = 13.sp,
                  color = TextMuted,
                  textAlign = TextAlign.Center,
                  lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                  onClick = {
                    editingMedication = null
                    showFormDialog = true
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("medications_empty_add_btn")
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Add First Medication", fontWeight = FontWeight.SemiBold)
                }
              }
            }
          }
        } else {
          // Grouped Medication Cards
          groupedMedications.forEach { (slot, medsInSlot) ->
            item(key = "slot_header_${slot.name}") {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
              ) {
                Text(text = slot.emoji, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = slot.label,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = TextDark
                )
              }
            }

            items(medsInSlot, key = { it.id }) { med ->
              MedicationScheduleCard(
                medication = med,
                activeParentFilter = selectedParentFilter,
                todayLogs = todayLogs.filter { it.medicationId == med.id },
                onMarkTaken = { parentName ->
                  viewModel.markMedicationTaken(med, parentName)
                },
                onMarkSkipped = { parentName ->
                  viewModel.markMedicationSkipped(med, parentName)
                },
                onUndoDose = { parentName ->
                  viewModel.undoMedicationDose(med.id, parentName)
                },
                onToggleReminder = { enabled ->
                  if (enabled) requestNotificationPermissionIfNeeded()
                  viewModel.toggleMedicationReminder(med.id, enabled)
                },
                onEdit = {
                  editingMedication = med
                  showFormDialog = true
                },
                onDelete = {
                  medicationToDelete = med
                }
              )
            }
          }
        }

        // Recent Medication Intake History
        if (filteredHistory.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Recent Dose History",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = TextDark
            )
          }

          items(filteredHistory, key = { "log_${it.id}" }) { log ->
            val isTaken = log.status == MedicationDoseStatus.TAKEN
            Surface(
              color = Color.White,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, AppBorder),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isTaken) GreenBadgeBg else AmberBadgeBg),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = if (isTaken) Icons.Default.Check else Icons.Default.RemoveCircleOutline,
                    contentDescription = log.status.label,
                    tint = if (isTaken) GreenBadgeText else AmberBadgeText,
                    modifier = Modifier.size(18.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${log.parentName} • ${log.medicationName}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                  )
                  Text(
                    text = "${log.dosage} • ${log.timestampDisplay}",
                    fontSize = 11.sp,
                    color = TextMuted
                  )
                }
                Surface(
                  color = if (isTaken) GreenBadgeBg else AmberBadgeBg,
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text(
                    text = log.status.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isTaken) GreenBadgeText else AmberBadgeText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }
            }
          }
        }

        // Coordination Disclaimer
        item {
          Text(
            text = "Medication schedules and reminders are for family coordination only and do not replace advice from a physician or pharmacist.",
            fontSize = 11.sp,
            color = TextLight,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 6.dp, start = 12.dp, end = 12.dp)
          )
        }
      }
    }
  }

  if (showFormDialog) {
    val defaultParent = if (selectedParentFilter == "Mom" || selectedParentFilter == "Dad") {
      selectedParentFilter
    } else {
      "Mom"
    }
    MedicationFormDialog(
      initialMedication = editingMedication,
      defaultParent = defaultParent,
      onDismiss = {
        showFormDialog = false
        editingMedication = null
      },
      onSave = { name, dosage, parent, frequency, timeSlot, hour, minute, reminderEnabled, instructions, prescribedBy, stock ->
        val existing = editingMedication
        if (existing == null) {
          viewModel.addMedication(
            name = name,
            dosage = dosage,
            relatedParent = parent,
            frequency = frequency,
            timeSlot = timeSlot,
            hour = hour,
            minute = minute,
            reminderEnabled = reminderEnabled,
            instructions = instructions,
            prescribedBy = prescribedBy,
            stockRemaining = stock
          )
          Toast.makeText(context, "Medication added", Toast.LENGTH_SHORT).show()
        } else {
          viewModel.updateMedication(
            existing.copy(
              name = name,
              dosage = dosage,
              relatedParent = parent,
              frequency = frequency,
              timeSlot = timeSlot,
              hour = hour,
              minute = minute,
              reminderEnabled = reminderEnabled,
              instructions = instructions,
              prescribedBy = prescribedBy,
              stockRemaining = stock
            )
          )
          Toast.makeText(context, "Medication updated", Toast.LENGTH_SHORT).show()
        }
        showFormDialog = false
        editingMedication = null
      },
      onRequestNotificationPermission = requestNotificationPermissionIfNeeded
    )
  }

  medicationToDelete?.let { target ->
    AlertDialog(
      onDismissRequest = { medicationToDelete = null },
      containerColor = Color.White,
      title = { Text("Delete Medication?", fontWeight = FontWeight.Bold, color = TextDark) },
      text = {
        Text(
          text = "Remove ${target.name} (${target.dosage}) and its reminder alerts for ${target.relatedParent}?",
          fontSize = 14.sp,
          color = TextMuted
        )
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.deleteMedication(target.id)
            medicationToDelete = null
            Toast.makeText(context, "Medication removed", Toast.LENGTH_SHORT).show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = RedAttentionText),
          modifier = Modifier.heightIn(min = 48.dp)
        ) {
          Text("Delete")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { medicationToDelete = null },
          modifier = Modifier.heightIn(min = 48.dp)
        ) {
          Text("Cancel", color = TextMuted)
        }
      }
    )
  }
}

@Composable
private fun MedicationScheduleCard(
  medication: Medication,
  activeParentFilter: String,
  todayLogs: List<MedicationLog>,
  onMarkTaken: (String) -> Unit,
  onMarkSkipped: (String) -> Unit,
  onUndoDose: (String) -> Unit,
  onToggleReminder: (Boolean) -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  val parentBadgeColors = when {
    medication.relatedParent.equals("Mom", ignoreCase = true) -> Color(0xFFFFEFE6) to Color(0xFFC2410C)
    medication.relatedParent.equals("Dad", ignoreCase = true) -> BlueBadgeBg to BlueBadgeText
    else -> AppTealContainer to OnAppTealContainer
  }
  val displayParents = if (activeParentFilter == "Mom" || activeParentFilter == "Dad") {
    listOf(activeParentFilter)
  } else {
    medication.targetParents
  }

  Surface(
    color = Color.White,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, AppBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("medication_card_${medication.id}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Top row: Icon, Name/Dosage, Parent chip & Actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(AppTealContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Medication,
            contentDescription = null,
            tint = AppTeal,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = medication.name,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Spacer(modifier = Modifier.height(3.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(color = BlueBadgeBg, shape = RoundedCornerShape(6.dp)) {
              Text(
                text = medication.dosage,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = BlueBadgeText,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
            Surface(color = parentBadgeColors.first, shape = RoundedCornerShape(6.dp)) {
              Text(
                text = medication.relatedParent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = parentBadgeColors.second,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onEdit,
            modifier = Modifier
              .size(48.dp)
              .testTag("med_edit_${medication.id}")
          ) {
            Icon(
              imageVector = Icons.Default.Edit,
              contentDescription = "Edit ${medication.name}",
              tint = TextMuted,
              modifier = Modifier.size(18.dp)
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier
              .size(48.dp)
              .testTag("med_delete_${medication.id}")
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = "Delete ${medication.name}",
              tint = RedAttentionText,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      // Schedule & Reminder Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(
            imageVector = Icons.Default.AccessTime,
            contentDescription = null,
            tint = AppTeal,
            modifier = Modifier.size(15.dp)
          )
          Text(
            text = "${medication.formattedTime} • ${medication.frequency.label}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TextMuted
          )
        }

        if (medication.frequency != MedicationFrequency.AS_NEEDED) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onToggleReminder(!medication.reminderEnabled) }
              .padding(horizontal = 6.dp, vertical = 4.dp)
              .testTag("med_bell_toggle_${medication.id}")
          ) {
            Icon(
              imageVector = if (medication.reminderEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
              contentDescription = if (medication.reminderEnabled) "Reminder on" else "Reminder off",
              tint = if (medication.reminderEnabled) AppTeal else TextLight,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (medication.reminderEnabled) "On" else "Off",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (medication.reminderEnabled) AppTeal else TextLight
            )
          }
        }
      }

      // Instructions / Doctor / Stock info
      if (medication.instructions.isNotBlank() || medication.prescribedBy.isNotBlank() || medication.stockRemaining != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          val metaParts = buildList {
            if (medication.instructions.isNotBlank()) add(medication.instructions)
            if (medication.prescribedBy.isNotBlank()) add(medication.prescribedBy)
          }
          if (metaParts.isNotEmpty()) {
            Text(
              text = metaParts.joinToString(" • "),
              fontSize = 12.sp,
              color = TextMuted,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f)
            )
          } else {
            Spacer(modifier = Modifier.weight(1f))
          }
          medication.stockRemaining?.let { stock ->
            Surface(
              color = if (medication.isLowStock) RedAttentionBg else AppSurfaceVariant,
              shape = RoundedCornerShape(6.dp)
            ) {
              Text(
                text = "$stock left",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (medication.isLowStock) RedAttentionText else TextMuted,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }
      }

      HorizontalDivider(color = AppBorderLight, thickness = 1.dp)

      // Dose Tracking Actions (separate row per target parent so Mom & Dad log independently)
      displayParents.forEach { parentName ->
        val existingLog = todayLogs.firstOrNull { it.parentName.equals(parentName, ignoreCase = true) }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          if (displayParents.size > 1) {
            Text(
              text = parentName,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = TextDark,
              modifier = Modifier.width(44.dp)
            )
          }

          if (existingLog != null) {
            val isTaken = existingLog.status == MedicationDoseStatus.TAKEN
            Surface(
              color = if (isTaken) GreenBadgeBg else AmberBadgeBg,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = if (isTaken) Icons.Default.CheckCircle else Icons.Default.RemoveCircleOutline,
                  contentDescription = null,
                  tint = if (isTaken) GreenBadgeText else AmberBadgeText,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "${existingLog.status.label} • ${existingLog.timestampDisplay.substringAfter("• ").trim()}",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (isTaken) GreenBadgeText else AmberBadgeText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(
              onClick = { onUndoDose(parentName) },
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("med_undo_${medication.id}_${parentName.lowercase()}")
            ) {
              Text("Undo", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
            }
          } else {
            Button(
              onClick = { onMarkTaken(parentName) },
              colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("med_take_${medication.id}_${parentName.lowercase()}")
            ) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Mark Taken", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
              onClick = { onMarkSkipped(parentName) },
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, AppBorder),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("med_skip_${medication.id}_${parentName.lowercase()}")
            ) {
              Text("Skip", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextMuted)
            }
          }
        }
      }
    }
  }
}
