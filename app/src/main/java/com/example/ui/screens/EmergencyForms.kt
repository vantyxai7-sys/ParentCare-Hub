package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EmergencyContact
import com.example.model.EmergencyContactRole
import com.example.model.ParentMedicalProfile
import com.example.ui.theme.*

private val BLOOD_TYPES = listOf("Unknown", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

@Composable
internal fun MedicalInfoFormDialog(
  parentName: String,
  initialProfile: ParentMedicalProfile,
  onDismiss: () -> Unit,
  onSave: (ParentMedicalProfile) -> Unit
) {
  var fullName by remember { mutableStateOf(initialProfile.fullName) }
  var dateOfBirth by remember { mutableStateOf(initialProfile.dateOfBirth) }
  var bloodType by remember { mutableStateOf(initialProfile.bloodType.ifBlank { "Unknown" }) }
  var allergies by remember { mutableStateOf(initialProfile.allergies) }
  var conditions by remember { mutableStateOf(initialProfile.conditions) }
  var insuranceProvider by remember { mutableStateOf(initialProfile.insuranceProvider) }
  var insurancePolicyId by remember { mutableStateOf(initialProfile.insurancePolicyId) }
  var preferredHospital by remember { mutableStateOf(initialProfile.preferredHospital) }
  var primaryDoctorName by remember { mutableStateOf(initialProfile.primaryDoctorName) }
  var primaryDoctorPhone by remember { mutableStateOf(initialProfile.primaryDoctorPhone) }
  var pharmacyName by remember { mutableStateOf(initialProfile.pharmacyName) }
  var pharmacyPhone by remember { mutableStateOf(initialProfile.pharmacyPhone) }
  var emergencyNotes by remember { mutableStateOf(initialProfile.emergencyNotes) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    title = {
      Text(
        text = "$parentName's Medical Info Card",
        fontWeight = FontWeight.Bold,
        color = TextDark
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedTextField(
          value = fullName,
          onValueChange = { fullName = it },
          label = { Text("Full Legal Name") },
          placeholder = { Text("e.g. Mary Johnson") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("medical_full_name_input")
        )

        OutlinedTextField(
          value = dateOfBirth,
          onValueChange = { dateOfBirth = it },
          label = { Text("Date of Birth / Age") },
          placeholder = { Text("e.g. Apr 14, 1948 (78)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Blood Type",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMuted
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            BLOOD_TYPES.forEach { bt ->
              val selected = bloodType.equals(bt, ignoreCase = true)
              FilterChip(
                selected = selected,
                onClick = { bloodType = bt },
                label = { Text(bt, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = if (bt == "Unknown") AppTealContainer else RedAttentionBg,
                  selectedLabelColor = if (bt == "Unknown") OnAppTealContainer else RedAttentionText
                ),
                modifier = Modifier.heightIn(min = 48.dp)
              )
            }
          }
        }

        OutlinedTextField(
          value = allergies,
          onValueChange = { allergies = it },
          label = { Text("Allergies (Important)") },
          placeholder = { Text("e.g. Penicillin, Sulfa drugs, Peanuts") },
          minLines = 2,
          maxLines = 3,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("medical_allergies_input")
        )

        OutlinedTextField(
          value = conditions,
          onValueChange = { conditions = it },
          label = { Text("Medical Conditions") },
          placeholder = { Text("e.g. Hypertension, Type 2 Diabetes") },
          minLines = 2,
          maxLines = 3,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = primaryDoctorName,
          onValueChange = { primaryDoctorName = it },
          label = { Text("Primary Care Doctor") },
          placeholder = { Text("e.g. Dr. Patel") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = primaryDoctorPhone,
          onValueChange = { primaryDoctorPhone = it },
          label = { Text("Doctor Phone Number") },
          placeholder = { Text("e.g. +1 555-0140") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = pharmacyName,
          onValueChange = { pharmacyName = it },
          label = { Text("Preferred Pharmacy") },
          placeholder = { Text("e.g. CVS Main St") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = pharmacyPhone,
          onValueChange = { pharmacyPhone = it },
          label = { Text("Pharmacy Phone Number") },
          placeholder = { Text("e.g. +1 555-0188") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = preferredHospital,
          onValueChange = { preferredHospital = it },
          label = { Text("Preferred Hospital / ER") },
          placeholder = { Text("e.g. City General Hospital") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = insuranceProvider,
            onValueChange = { insuranceProvider = it },
            label = { Text("Insurance") },
            placeholder = { Text("Provider") },
            singleLine = true,
            modifier = Modifier.weight(1f)
          )
          OutlinedTextField(
            value = insurancePolicyId,
            onValueChange = { insurancePolicyId = it },
            label = { Text("Policy ID") },
            placeholder = { Text("Member #") },
            singleLine = true,
            modifier = Modifier.weight(1f)
          )
        }

        OutlinedTextField(
          value = emergencyNotes,
          onValueChange = { emergencyNotes = it },
          label = { Text("Emergency Notes") },
          placeholder = { Text("e.g. Pacemaker, hearing aid, spare key location") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            initialProfile.copy(
              parentName = parentName,
              fullName = fullName,
              dateOfBirth = dateOfBirth,
              bloodType = bloodType,
              allergies = allergies,
              conditions = conditions,
              insuranceProvider = insuranceProvider,
              insurancePolicyId = insurancePolicyId,
              preferredHospital = preferredHospital,
              primaryDoctorName = primaryDoctorName,
              primaryDoctorPhone = primaryDoctorPhone,
              pharmacyName = pharmacyName,
              pharmacyPhone = pharmacyPhone,
              emergencyNotes = emergencyNotes
            )
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("medical_save_btn")
      ) {
        Text("Save Card", fontWeight = FontWeight.SemiBold)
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

@Composable
internal fun EmergencyContactFormDialog(
  initialContact: EmergencyContact?,
  defaultParent: String,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    relationship: String,
    phone: String,
    role: EmergencyContactRole,
    relatedParent: String,
    isPrimary: Boolean,
    notes: String
  ) -> Unit
) {
  val isEditing = initialContact != null
  var name by remember { mutableStateOf(initialContact?.name ?: "") }
  var relationship by remember { mutableStateOf(initialContact?.relationship ?: "") }
  var phone by remember { mutableStateOf(initialContact?.phone ?: "") }
  var role by remember { mutableStateOf(initialContact?.role ?: EmergencyContactRole.FAMILY) }
  var parent by remember { mutableStateOf(initialContact?.relatedParent ?: defaultParent) }
  var isPrimary by remember { mutableStateOf(initialContact?.isPrimary ?: false) }
  var notes by remember { mutableStateOf(initialContact?.notes ?: "") }

  var nameError by remember { mutableStateOf(false) }
  var phoneError by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    title = {
      Text(
        text = if (isEditing) "Edit Emergency Contact" else "Add Emergency Contact",
        fontWeight = FontWeight.Bold,
        color = TextDark
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            if (it.isNotBlank()) nameError = false
          },
          label = { Text("Contact Name *") },
          placeholder = { Text("e.g. Dr. Patel, Uncle Raj") },
          isError = nameError,
          supportingText = if (nameError) {
            { Text("Enter a contact name") }
          } else null,
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("emergency_contact_name_input")
        )

        OutlinedTextField(
          value = phone,
          onValueChange = {
            phone = it
            if (it.isNotBlank()) phoneError = false
          },
          label = { Text("Phone Number *") },
          placeholder = { Text("e.g. +1 555-0199") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          isError = phoneError,
          supportingText = if (phoneError) {
            { Text("Enter a phone number") }
          } else null,
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("emergency_contact_phone_input")
        )

        OutlinedTextField(
          value = relationship,
          onValueChange = { relationship = it },
          label = { Text("Relationship / Specialty") },
          placeholder = { Text("e.g. Cardiologist, Next-door neighbor") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            EmergencyContactRole.values().forEach { item ->
              val selected = role == item
              FilterChip(
                selected = selected,
                onClick = { role = item },
                label = { Text("${item.emoji} ${item.label}", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = AppTealContainer,
                  selectedLabelColor = OnAppTealContainer
                ),
                modifier = Modifier.heightIn(min = 48.dp)
              )
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Applies To", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Mom", "Dad", "Both").forEach { opt ->
              val selected = parent.equals(opt, ignoreCase = true)
              FilterChip(
                selected = selected,
                onClick = { parent = opt },
                label = { Text(opt, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = AppTealContainer,
                  selectedLabelColor = OnAppTealContainer
                ),
                modifier = Modifier.heightIn(min = 48.dp)
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Pin as Primary Quick-Dial",
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = TextDark
            )
            Text(
              text = "Shows at the top for instant calling",
              fontSize = 11.sp,
              color = TextMuted
            )
          }
          Switch(
            checked = isPrimary,
            onCheckedChange = { isPrimary = it },
            colors = SwitchDefaults.colors(checkedTrackColor = AppTeal),
            modifier = Modifier.testTag("emergency_contact_primary_switch")
          )
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Notes (Optional)") },
          placeholder = { Text("e.g. Available 24/7, has spare key") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val validName = name.isNotBlank()
          val validPhone = phone.isNotBlank()
          nameError = !validName
          phoneError = !validPhone
          if (validName && validPhone) {
            onSave(name, relationship, phone, role, parent, isPrimary, notes)
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("emergency_contact_save_btn")
      ) {
        Text(if (isEditing) "Save Changes" else "Add Contact", fontWeight = FontWeight.SemiBold)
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

@Composable
internal fun EmergencyNumberDialog(
  currentNumber: String,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit
) {
  var numberInput by remember { mutableStateOf(currentNumber) }
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    title = {
      Text("Local Emergency Number", fontWeight = FontWeight.Bold, color = TextDark)
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Select or enter the emergency services number for your parents' area.",
          fontSize = 13.sp,
          color = TextMuted
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf("911", "112", "999", "000").forEach { preset ->
            val selected = numberInput.trim() == preset
            FilterChip(
              selected = selected,
              onClick = { numberInput = preset },
              label = { Text(preset, fontWeight = FontWeight.Bold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = RedAttentionBg,
                selectedLabelColor = RedAttentionText
              ),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
            )
          }
        }
        OutlinedTextField(
          value = numberInput,
          onValueChange = { input ->
            numberInput = input.filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }.take(15)
          },
          label = { Text("Custom Number") },
          placeholder = { Text("e.g. 108, 102, 911") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("local_emergency_number_input")
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(numberInput.trim()) },
        colors = ButtonDefaults.buttonColors(containerColor = RedAttentionText),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("local_emergency_number_save_btn")
      ) {
        Text("Save Number", fontWeight = FontWeight.SemiBold)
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
