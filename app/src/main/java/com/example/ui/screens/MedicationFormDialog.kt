package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Medication
import com.example.model.MedicationFrequency
import com.example.model.MedicationTimeSlot
import com.example.ui.theme.*
import java.util.Locale

@Composable
internal fun MedicationFormDialog(
  initialMedication: Medication?,
  defaultParent: String,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    dosage: String,
    relatedParent: String,
    frequency: MedicationFrequency,
    timeSlot: MedicationTimeSlot,
    hour: Int,
    minute: Int,
    reminderEnabled: Boolean,
    instructions: String,
    prescribedBy: String,
    stockRemaining: Int?
  ) -> Unit,
  onRequestNotificationPermission: () -> Unit
) {
  val context = LocalContext.current
  val isEditing = initialMedication != null

  var name by remember { mutableStateOf(initialMedication?.name ?: "") }
  var dosage by remember { mutableStateOf(initialMedication?.dosage ?: "") }
  var parent by remember { mutableStateOf(initialMedication?.relatedParent ?: defaultParent) }
  var frequency by remember { mutableStateOf(initialMedication?.frequency ?: MedicationFrequency.DAILY) }
  var timeSlot by remember { mutableStateOf(initialMedication?.timeSlot ?: MedicationTimeSlot.MORNING) }
  var hour by remember { mutableIntStateOf(initialMedication?.hour ?: timeSlot.defaultHour) }
  var minute by remember { mutableIntStateOf(initialMedication?.minute ?: timeSlot.defaultMinute) }
  var reminderEnabled by remember { mutableStateOf(initialMedication?.reminderEnabled ?: true) }
  var instructions by remember { mutableStateOf(initialMedication?.instructions ?: "") }
  var prescribedBy by remember { mutableStateOf(initialMedication?.prescribedBy ?: "") }
  var stockText by remember { mutableStateOf(initialMedication?.stockRemaining?.toString() ?: "") }

  var nameError by remember { mutableStateOf(false) }
  var dosageError by remember { mutableStateOf(false) }

  val formattedTime = remember(hour, minute) {
    val amPm = if (hour >= 12) "PM" else "AM"
    val displayHour = when {
      hour == 0 -> 12
      hour > 12 -> hour - 12
      else -> hour
    }
    String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, amPm)
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    title = {
      Text(
        text = if (isEditing) "Edit Medication" else "Add Medication",
        fontWeight = FontWeight.Bold,
        color = TextDark
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            if (it.isNotBlank()) nameError = false
          },
          label = { Text("Medication Name *") },
          placeholder = { Text("e.g. Lisinopril, Vitamin D") },
          isError = nameError,
          supportingText = if (nameError) {
            { Text("Enter a medication name") }
          } else null,
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("med_name_input")
        )

        OutlinedTextField(
          value = dosage,
          onValueChange = {
            dosage = it
            if (it.isNotBlank()) dosageError = false
          },
          label = { Text("Dosage *") },
          placeholder = { Text("e.g. 10 mg, 1 tablet") },
          isError = dosageError,
          supportingText = if (dosageError) {
            { Text("Enter dosage details") }
          } else null,
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("med_dosage_input")
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "For",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMuted
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            listOf("Mom", "Dad", "Both").forEach { option ->
              val selected = parent.equals(option, ignoreCase = true)
              FilterChip(
                selected = selected,
                onClick = { parent = option },
                label = { Text(option, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = AppTealContainer,
                  selectedLabelColor = OnAppTealContainer
                ),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("med_parent_${option.lowercase()}")
              )
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Time of Day",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMuted
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            MedicationTimeSlot.values().forEach { slot ->
              val selected = timeSlot == slot
              FilterChip(
                selected = selected,
                onClick = {
                  timeSlot = slot
                  hour = slot.defaultHour
                  minute = slot.defaultMinute
                },
                label = { Text("${slot.emoji} ${slot.label}", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = AppTealContainer,
                  selectedLabelColor = OnAppTealContainer
                ),
                modifier = Modifier.heightIn(min = 48.dp)
              )
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Frequency",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMuted
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            MedicationFrequency.values().forEach { freq ->
              val selected = frequency == freq
              FilterChip(
                selected = selected,
                onClick = {
                  frequency = freq
                  if (freq == MedicationFrequency.AS_NEEDED) reminderEnabled = false
                },
                label = { Text(freq.label, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = AppTealContainer,
                  selectedLabelColor = OnAppTealContainer
                ),
                modifier = Modifier.heightIn(min = 48.dp)
              )
            }
          }
        }

        // Reminder Time Picker
        Surface(
          color = AppSurfaceVariant,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, AppBorder),
          modifier = Modifier
            .fillMaxWidth()
            .clickable {
              TimePickerDialog(
                context,
                { _, selectedHour, selectedMinute ->
                  hour = selectedHour
                  minute = selectedMinute
                },
                hour,
                minute,
                false
              ).show()
            }
            .testTag("med_time_picker_btn")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Pick reminder time",
                tint = AppTeal,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Reminder Time",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark
              )
            }
            Text(
              text = formattedTime,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = AppTeal
            )
          }
        }

        if (frequency != MedicationFrequency.AS_NEEDED) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Local Reminder Alert",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
              )
              Text(
                text = "Send a notification at $formattedTime",
                fontSize = 11.sp,
                color = TextMuted
              )
            }
            Switch(
              checked = reminderEnabled,
              onCheckedChange = { checked ->
                reminderEnabled = checked
                if (checked) onRequestNotificationPermission()
              },
              colors = SwitchDefaults.colors(checkedTrackColor = AppTeal),
              modifier = Modifier.testTag("med_reminder_switch")
            )
          }
        }

        OutlinedTextField(
          value = instructions,
          onValueChange = { instructions = it },
          label = { Text("Instructions (Optional)") },
          placeholder = { Text("e.g. Take with food and water") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = prescribedBy,
            onValueChange = { prescribedBy = it },
            label = { Text("Prescribed By") },
            placeholder = { Text("Dr. Name") },
            singleLine = true,
            modifier = Modifier.weight(1.3f)
          )
          OutlinedTextField(
            value = stockText,
            onValueChange = { input ->
              stockText = input.filter { it.isDigit() }.take(4)
            },
            label = { Text("Qty Left") },
            placeholder = { Text("30") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(0.9f)
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val validName = name.isNotBlank()
          val validDosage = dosage.isNotBlank()
          nameError = !validName
          dosageError = !validDosage
          if (validName && validDosage) {
            onSave(
              name,
              dosage,
              parent,
              frequency,
              timeSlot,
              hour,
              minute,
              reminderEnabled && frequency != MedicationFrequency.AS_NEEDED,
              instructions,
              prescribedBy,
              stockText.toIntOrNull()
            )
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("med_save_btn")
      ) {
        Text(if (isEditing) "Save Changes" else "Add Medication", fontWeight = FontWeight.SemiBold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp)
      ) {
        Text("Cancel", color = TextMuted)
      }
    }
  )
}
