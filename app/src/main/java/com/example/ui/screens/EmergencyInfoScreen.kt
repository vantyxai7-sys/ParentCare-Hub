package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.*
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun EmergencyInfoScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val medicalProfiles by viewModel.medicalProfiles.collectAsStateWithLifecycle()
  val allContacts by viewModel.emergencyContacts.collectAsStateWithLifecycle()
  val allMedications by viewModel.medications.collectAsStateWithLifecycle()
  val localEmergencyNumber by viewModel.localEmergencyNumber.collectAsStateWithLifecycle()

  var selectedParent by remember { mutableStateOf("Mom") }
  var showMedicalDialog by remember { mutableStateOf(false) }
  var showContactDialog by remember { mutableStateOf(false) }
  var editingContact by remember { mutableStateOf<EmergencyContact?>(null) }
  var contactToDelete by remember { mutableStateOf<EmergencyContact?>(null) }
  var showEmergencyNumberDialog by remember { mutableStateOf(false) }

  val currentProfile = remember(medicalProfiles, selectedParent) {
    medicalProfiles.firstOrNull { it.parentName.equals(selectedParent, ignoreCase = true) }
      ?: ParentMedicalProfile(parentName = selectedParent)
  }

  val parentContacts = remember(allContacts, selectedParent) {
    allContacts
      .filter {
        it.relatedParent.equals("Both", ignoreCase = true) ||
          it.relatedParent.equals(selectedParent, ignoreCase = true)
      }
      .sortedWith(compareByDescending<EmergencyContact> { it.isPrimary }.thenBy { it.name.lowercase() })
  }

  val parentMedications = remember(allMedications, selectedParent) {
    allMedications.filter {
      it.isActive && (it.relatedParent.equals("Both", ignoreCase = true) ||
        it.relatedParent.equals(selectedParent, ignoreCase = true))
    }
  }

  val primaryContacts = remember(parentContacts) {
    parentContacts.filter { it.isPrimary }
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
      // Top Header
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
            .testTag("emergency_back_btn")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = TextDark
          )
        }

        Text(
          text = "Emergency & Medical",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark,
          modifier = Modifier.testTag("emergency_title")
        )

        IconButton(
          onClick = {
            editingContact = null
            showContactDialog = true
          },
          modifier = Modifier
            .size(48.dp)
            .testTag("emergency_add_contact_btn")
        ) {
          Icon(
            imageVector = Icons.Default.PersonAdd,
            contentDescription = "Add emergency contact",
            tint = AppTeal,
            modifier = Modifier.size(24.dp)
          )
        }
      }

      // Parent Switcher: Mom / Dad
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        listOf("Mom" to "👵🏻", "Dad" to "👴🏻").forEach { (parent, emoji) ->
          val isSelected = selectedParent == parent
          val contactCount = allContacts.count {
            it.relatedParent.equals("Both", true) || it.relatedParent.equals(parent, true)
          }
          Surface(
            color = if (isSelected) AppTealContainer else Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) AppTeal else AppBorder),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(16.dp))
              .clickable { selectedParent = parent }
              .testTag("emergency_tab_${parent.lowercase()}")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(emoji, fontSize = 18.sp)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "$parent ($contactCount)",
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) OnAppTealContainer else TextMuted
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
        // 1. Quick-Dial Emergency Services Banner
        item {
          Surface(
            color = RedAttentionBg,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, RedAttentionText.copy(alpha = 0.35f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("emergency_quick_dial_banner")
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  Box(
                    modifier = Modifier
                      .size(42.dp)
                      .clip(CircleShape)
                      .background(RedAttentionText),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.PhoneInTalk,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(22.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text = "Quick-Dial Emergency",
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Bold,
                      color = TextDark
                    )
                    Text(
                      text = if (localEmergencyNumber.isNotBlank()) {
                        "Local emergency line: $localEmergencyNumber"
                      } else {
                        "Set your area's emergency number (911 / 112 / 999)"
                      },
                      fontSize = 12.sp,
                      color = RedAttentionText
                    )
                  }
                }

                IconButton(
                  onClick = { showEmergencyNumberDialog = true },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("edit_emergency_number_btn")
                ) {
                  Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Configure local emergency number",
                    tint = RedAttentionText,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Button(
                  onClick = {
                    if (localEmergencyNumber.isNotBlank()) {
                      launchDialer(context, localEmergencyNumber)
                    } else {
                      showEmergencyNumberDialog = true
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = RedAttentionText),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("dial_local_emergency_btn")
                ) {
                  Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (localEmergencyNumber.isNotBlank()) "Call $localEmergencyNumber" else "Set Number",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                  )
                }

                if (currentProfile.primaryDoctorPhone.isNotBlank()) {
                  OutlinedButton(
                    onClick = { launchDialer(context, currentProfile.primaryDoctorPhone) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RedAttentionText.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                      containerColor = Color.White,
                      contentColor = TextDark
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                  ) {
                    Icon(
                      Icons.Default.MedicalServices,
                      contentDescription = null,
                      tint = AppTeal,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = currentProfile.primaryDoctorName.ifBlank { "Doctor" },
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1
                    )
                  }
                }

                primaryContacts.take(3).forEach { contact ->
                  OutlinedButton(
                    onClick = { launchDialer(context, contact.phone) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AppTeal.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                      containerColor = Color.White,
                      contentColor = TextDark
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                  ) {
                    Icon(
                      Icons.Default.Star,
                      contentDescription = null,
                      tint = AmberBadgeText,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = contact.name,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1
                    )
                  }
                }
              }
            }
          }
        }

        // 2. Parent Medical Info Card
        item {
          ParentMedicalInfoCard(
            profile = currentProfile,
            medications = parentMedications,
            onEdit = { showMedicalDialog = true },
            onShare = {
              shareMedicalSummary(
                context = context,
                profile = currentProfile,
                medications = parentMedications,
                contacts = parentContacts
              )
            },
            onCallPhone = { number -> launchDialer(context, number) }
          )
        }

        // 3. Emergency Contacts Section Header
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "$selectedParent's Emergency Contacts",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = TextDark
            )
            TextButton(
              onClick = {
                editingContact = null
                showContactDialog = true
              },
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("emergency_add_contact_link")
            ) {
              Icon(Icons.Default.Add, contentDescription = null, tint = AppTeal, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Add", fontWeight = FontWeight.Bold, color = AppTeal, fontSize = 13.sp)
            }
          }
        }

        if (parentContacts.isEmpty()) {
          item {
            Surface(
              color = Color.White,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, AppBorder),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AppTealContainer),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.ContactPhone,
                    contentDescription = null,
                    tint = AppTeal,
                    modifier = Modifier.size(24.dp)
                  )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = "No emergency contacts for $selectedParent yet",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = TextDark,
                  textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Add doctors, nearby neighbors, pharmacy, or family numbers for instant one-tap calling.",
                  fontSize = 12.sp,
                  color = TextMuted,
                  textAlign = TextAlign.Center,
                  lineHeight = 17.sp
                )
              }
            }
          }
        } else {
          items(parentContacts, key = { it.id }) { contact ->
            EmergencyContactCard(
              contact = contact,
              onCall = { launchDialer(context, contact.phone) },
              onSms = { launchSms(context, contact.phone) },
              onTogglePrimary = {
                viewModel.toggleEmergencyContactPrimary(contact.id, !contact.isPrimary)
              },
              onEdit = {
                editingContact = contact
                showContactDialog = true
              },
              onDelete = { contactToDelete = contact }
            )
          }
        }

        item {
          Text(
            text = "All medical info cards and emergency contacts are stored privately on this device for offline access. In a life-threatening emergency, call your local emergency services immediately.",
            fontSize = 11.sp,
            color = TextLight,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 6.dp, start = 8.dp, end = 8.dp)
          )
        }
      }
    }
  }

  if (showMedicalDialog) {
    MedicalInfoFormDialog(
      parentName = selectedParent,
      initialProfile = currentProfile,
      onDismiss = { showMedicalDialog = false },
      onSave = { updated ->
        viewModel.saveMedicalProfile(updated)
        showMedicalDialog = false
        Toast.makeText(context, "$selectedParent's medical card saved", Toast.LENGTH_SHORT).show()
      }
    )
  }

  if (showContactDialog) {
    EmergencyContactFormDialog(
      initialContact = editingContact,
      defaultParent = selectedParent,
      onDismiss = {
        showContactDialog = false
        editingContact = null
      },
      onSave = { name, relationship, phone, role, relatedParent, isPrimary, notes ->
        val existing = editingContact
        if (existing == null) {
          viewModel.addEmergencyContact(name, relationship, phone, role, relatedParent, isPrimary, notes)
          Toast.makeText(context, "Emergency contact added", Toast.LENGTH_SHORT).show()
        } else {
          viewModel.updateEmergencyContact(
            existing.copy(
              name = name,
              relationship = relationship,
              phone = phone,
              role = role,
              relatedParent = relatedParent,
              isPrimary = isPrimary,
              notes = notes
            )
          )
          Toast.makeText(context, "Emergency contact updated", Toast.LENGTH_SHORT).show()
        }
        showContactDialog = false
        editingContact = null
      }
    )
  }

  if (showEmergencyNumberDialog) {
    EmergencyNumberDialog(
      currentNumber = localEmergencyNumber,
      onDismiss = { showEmergencyNumberDialog = false },
      onSave = { num ->
        viewModel.updateLocalEmergencyNumber(num)
        showEmergencyNumberDialog = false
        if (num.isNotBlank()) {
          Toast.makeText(context, "Emergency number set to $num", Toast.LENGTH_SHORT).show()
        }
      }
    )
  }

  contactToDelete?.let { target ->
    AlertDialog(
      onDismissRequest = { contactToDelete = null },
      containerColor = Color.White,
      title = { Text("Remove Contact?", fontWeight = FontWeight.Bold, color = TextDark) },
      text = {
        Text(
          text = "Remove ${target.name} (${target.phone}) from emergency quick-dial?",
          fontSize = 14.sp,
          color = TextMuted
        )
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.deleteEmergencyContact(target.id)
            contactToDelete = null
            Toast.makeText(context, "Contact removed", Toast.LENGTH_SHORT).show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = RedAttentionText),
          modifier = Modifier.heightIn(min = 48.dp)
        ) {
          Text("Remove")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { contactToDelete = null },
          modifier = Modifier.heightIn(min = 48.dp)
        ) {
          Text("Cancel", color = TextMuted)
        }
      }
    )
  }
}

@Composable
private fun ParentMedicalInfoCard(
  profile: ParentMedicalProfile,
  medications: List<Medication>,
  onEdit: () -> Unit,
  onShare: () -> Unit,
  onCallPhone: (String) -> Unit
) {
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, AppBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("medical_info_card_${profile.parentName.lowercase()}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Card Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (profile.parentName == "Mom") Color(0xFFFFEFE6) else BlueBadgeBg),
          contentAlignment = Alignment.Center
        ) {
          Text(if (profile.parentName == "Mom") "👵🏻" else "👴🏻", fontSize = 22.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${profile.parentName}'s Medical Card",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          if (profile.fullName.isNotBlank() || profile.dateOfBirth.isNotBlank()) {
            Text(
              text = listOf(profile.fullName, profile.dateOfBirth)
                .filter { it.isNotBlank() }
                .joinToString(" • "),
              fontSize = 12.sp,
              color = TextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
        if (profile.bloodType.isNotBlank() && !profile.bloodType.equals("Unknown", true)) {
          Surface(
            color = RedAttentionBg,
            shape = RoundedCornerShape(8.dp)
          ) {
            Text(
              text = profile.bloodType,
              fontSize = 12.sp,
              fontWeight = FontWeight.ExtraBold,
              color = RedAttentionText,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
      }

      if (!profile.hasAnyInfo && medications.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "Keep critical details ready for EMTs, hospital visits, or family caregivers: blood type, allergies, conditions, doctor, and insurance.",
            fontSize = 12.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp
          )
          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = onEdit,
            colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("medical_card_add_btn")
          ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Medical Info", fontWeight = FontWeight.SemiBold)
          }
        }
      } else {
        // High-visibility Allergies Alert
        if (profile.allergies.isNotBlank()) {
          Surface(
            color = RedAttentionBg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, RedAttentionText.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.Top
            ) {
              Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = "Allergies alert",
                tint = RedAttentionText,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "ALLERGIES",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = RedAttentionText
                )
                Text(
                  text = profile.allergies,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = TextDark
                )
              }
            }
          }
        }

        if (profile.conditions.isNotBlank()) {
          MedicalDetailRow(
            icon = Icons.Default.FavoriteBorder,
            label = "Conditions",
            value = profile.conditions
          )
        }

        if (medications.isNotEmpty()) {
          MedicalDetailRow(
            icon = Icons.Default.Medication,
            label = "Active Medications (${medications.size})",
            value = medications.joinToString(", ") { "${it.name} ${it.dosage}" }
          )
        }

        if (profile.primaryDoctorName.isNotBlank() || profile.primaryDoctorPhone.isNotBlank()) {
          MedicalDetailRow(
            icon = Icons.Default.MedicalServices,
            label = "Primary Doctor",
            value = listOf(profile.primaryDoctorName, profile.primaryDoctorPhone)
              .filter { it.isNotBlank() }
              .joinToString(" • "),
            phoneToCall = profile.primaryDoctorPhone.takeIf { it.isNotBlank() },
            onCallPhone = onCallPhone
          )
        }

        if (profile.pharmacyName.isNotBlank() || profile.pharmacyPhone.isNotBlank()) {
          MedicalDetailRow(
            icon = Icons.Default.LocalPharmacy,
            label = "Pharmacy",
            value = listOf(profile.pharmacyName, profile.pharmacyPhone)
              .filter { it.isNotBlank() }
              .joinToString(" • "),
            phoneToCall = profile.pharmacyPhone.takeIf { it.isNotBlank() },
            onCallPhone = onCallPhone
          )
        }

        if (profile.preferredHospital.isNotBlank()) {
          MedicalDetailRow(
            icon = Icons.Default.LocalHospital,
            label = "Preferred Hospital",
            value = profile.preferredHospital
          )
        }

        if (profile.insuranceProvider.isNotBlank() || profile.insurancePolicyId.isNotBlank()) {
          MedicalDetailRow(
            icon = Icons.Default.Badge,
            label = "Insurance",
            value = listOf(
              profile.insuranceProvider,
              profile.insurancePolicyId.takeIf { it.isNotBlank() }?.let { "ID: $it" } ?: ""
            ).filter { it.isNotBlank() }.joinToString(" • ")
          )
        }

        if (profile.emergencyNotes.isNotBlank()) {
          MedicalDetailRow(
            icon = Icons.Default.Info,
            label = "Emergency Notes",
            value = profile.emergencyNotes
          )
        }

        HorizontalDivider(color = AppBorderLight, thickness = 1.dp)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedButton(
            onClick = onEdit,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, AppBorder),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("medical_card_edit_btn")
          ) {
            Icon(Icons.Default.Edit, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Edit Card", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
          }

          Button(
            onClick = onShare,
            colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("medical_card_share_btn")
          ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share Summary", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
          }
        }

        if (profile.updatedAtDisplay.isNotBlank()) {
          Text(
            text = "Last updated: ${profile.updatedAtDisplay}",
            fontSize = 11.sp,
            color = TextLight
          )
        }
      }
    }
  }
}

@Composable
private fun MedicalDetailRow(
  icon: ImageVector,
  label: String,
  value: String,
  phoneToCall: String? = null,
  onCallPhone: (String) -> Unit = {}
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = AppTeal,
      modifier = Modifier.size(18.dp)
    )
    Spacer(modifier = Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextMuted
      )
      Text(
        text = value,
        fontSize = 13.sp,
        color = TextDark,
        lineHeight = 18.sp
      )
    }
    if (phoneToCall != null) {
      IconButton(
        onClick = { onCallPhone(phoneToCall) },
        modifier = Modifier.size(48.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Call,
          contentDescription = "Call $label",
          tint = AppTeal,
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}

@Composable
private fun EmergencyContactCard(
  contact: EmergencyContact,
  onCall: () -> Unit,
  onSms: () -> Unit,
  onTogglePrimary: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(if (contact.isPrimary) 1.2.dp else 1.dp, if (contact.isPrimary) AppTeal.copy(alpha = 0.6f) else AppBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("emergency_contact_card_${contact.id}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (contact.role == EmergencyContactRole.AMBULANCE) RedAttentionBg else AppTealContainer),
          contentAlignment = Alignment.Center
        ) {
          Text(contact.role.emoji, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = contact.name,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = TextDark,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false)
            )
            if (contact.isPrimary) {
              Surface(color = AmberBadgeBg, shape = RoundedCornerShape(6.dp)) {
                Text(
                  text = "Primary",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = AmberBadgeText,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
          }
          Text(
            text = listOf(contact.role.label, contact.relationship, contact.relatedParent)
              .filter { it.isNotBlank() }
              .joinToString(" • "),
            fontSize = 12.sp,
            color = TextMuted
          )
          Text(
            text = contact.phone,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = AppTealDark
          )
        }

        IconButton(
          onClick = onTogglePrimary,
          modifier = Modifier
            .size(48.dp)
            .testTag("emergency_star_${contact.id}")
        ) {
          Icon(
            imageVector = if (contact.isPrimary) Icons.Default.Star else Icons.Default.StarBorder,
            contentDescription = if (contact.isPrimary) "Unpin primary contact" else "Pin as primary contact",
            tint = if (contact.isPrimary) AmberBadgeText else TextLight,
            modifier = Modifier.size(22.dp)
          )
        }
      }

      if (contact.notes.isNotBlank()) {
        Text(
          text = contact.notes,
          fontSize = 12.sp,
          color = TextMuted
        )
      }

      HorizontalDivider(color = AppBorderLight, thickness = 1.dp)

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = onCall,
          colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("emergency_call_${contact.id}")
        ) {
          Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Call", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedButton(
          onClick = onSms,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, AppBorder),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("emergency_sms_${contact.id}")
        ) {
          Icon(
            Icons.AutoMirrored.Filled.Message,
            contentDescription = null,
            tint = BlueBadgeText,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("SMS", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
        }
        IconButton(
          onClick = onEdit,
          modifier = Modifier.size(48.dp)
        ) {
          Icon(
            Icons.Default.Edit,
            contentDescription = "Edit ${contact.name}",
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.size(48.dp)
        ) {
          Icon(
            Icons.Default.DeleteOutline,
            contentDescription = "Delete ${contact.name}",
            tint = RedAttentionText,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

private fun launchDialer(context: Context, phone: String) {
  val sanitized = phone.trim()
  if (sanitized.isBlank()) return
  runCatching {
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized")))
  }.onFailure {
    Toast.makeText(context, "Unable to open phone dialer", Toast.LENGTH_SHORT).show()
  }
}

private fun launchSms(context: Context, phone: String) {
  val sanitized = phone.trim()
  if (sanitized.isBlank()) return
  runCatching {
    context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$sanitized")))
  }.onFailure {
    Toast.makeText(context, "Unable to open messaging app", Toast.LENGTH_SHORT).show()
  }
}

private fun shareMedicalSummary(
  context: Context,
  profile: ParentMedicalProfile,
  medications: List<Medication>,
  contacts: List<EmergencyContact>
) {
  val summary = buildString {
    appendLine("EMERGENCY MEDICAL SUMMARY — ${profile.parentName.uppercase()}")
    if (profile.fullName.isNotBlank()) appendLine("Name: ${profile.fullName}")
    if (profile.dateOfBirth.isNotBlank()) appendLine("DOB/Age: ${profile.dateOfBirth}")
    if (profile.bloodType.isNotBlank() && !profile.bloodType.equals("Unknown", true)) {
      appendLine("Blood Type: ${profile.bloodType}")
    }
    if (profile.allergies.isNotBlank()) appendLine("ALLERGIES: ${profile.allergies}")
    if (profile.conditions.isNotBlank()) appendLine("Conditions: ${profile.conditions}")
    if (medications.isNotEmpty()) {
      appendLine("Active Medications:")
      medications.forEach { med ->
        appendLine("  • ${med.name} (${med.dosage}) - ${med.frequency.label}, ${med.formattedTime}")
      }
    }
    if (profile.primaryDoctorName.isNotBlank() || profile.primaryDoctorPhone.isNotBlank()) {
      appendLine("Doctor: ${profile.primaryDoctorName} ${profile.primaryDoctorPhone}".trim())
    }
    if (profile.pharmacyName.isNotBlank() || profile.pharmacyPhone.isNotBlank()) {
      appendLine("Pharmacy: ${profile.pharmacyName} ${profile.pharmacyPhone}".trim())
    }
    if (profile.preferredHospital.isNotBlank()) appendLine("Hospital: ${profile.preferredHospital}")
    if (profile.insuranceProvider.isNotBlank() || profile.insurancePolicyId.isNotBlank()) {
      appendLine("Insurance: ${profile.insuranceProvider} ${profile.insurancePolicyId}".trim())
    }
    if (profile.emergencyNotes.isNotBlank()) appendLine("Notes: ${profile.emergencyNotes}")
    if (contacts.isNotEmpty()) {
      appendLine("Emergency Contacts:")
      contacts.take(4).forEach { c ->
        appendLine("  • ${c.name} (${c.role.label}): ${c.phone}")
      }
    }
  }.trim()

  val sendIntent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, "${profile.parentName}'s Emergency Medical Summary")
    putExtra(Intent.EXTRA_TEXT, summary)
  }
  runCatching {
    context.startActivity(Intent.createChooser(sendIntent, "Share Medical Summary"))
  }.onFailure {
    Toast.makeText(context, "Unable to open share sheet", Toast.LENGTH_SHORT).show()
  }
}
