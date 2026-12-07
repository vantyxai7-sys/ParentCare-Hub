package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppointmentType
import com.example.model.MockupScreen
import com.example.ui.AppointmentTab
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppointmentsScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val appointments by viewModel.appointments.collectAsState()
  val activeTab by viewModel.appointmentTab.collectAsState()
  val selectedDay by viewModel.selectedCalendarDay.collectAsState()
  var showAddDialog by remember { mutableStateOf(false) }

  val filteredAppointments = appointments.filter {
    if (activeTab == AppointmentTab.UPCOMING) !it.isPast else it.isPast
  }

  val currentMonthLabel = remember {
    SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Calendar.getInstance().time)
  }

  val weekDays = remember {
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
    val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
    (0..6).map {
      val label = dayFmt.format(cal.time)
      val num = cal.get(Calendar.DAY_OF_MONTH)
      cal.add(Calendar.DAY_OF_MONTH, 1)
      Pair(label, num)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBg)
      .padding(horizontal = 18.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // Header: Back Arrow, Appointments, (+) Add Button
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      IconButton(
        onClick = { viewModel.navigateTo(MockupScreen.HOME) },
        modifier = Modifier.testTag("appointments_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = TextDark
        )
      }

      Text(
        text = "Appointments",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.testTag("appointments_title")
      )

      IconButton(
        onClick = { showAddDialog = true },
        modifier = Modifier.testTag("appointments_add_btn")
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(AppTealContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add Appointment",
            tint = AppTeal,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Segmented Tabs: [Upcoming] [Past]
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0xFFF1F5F7))
        .padding(4.dp)
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(9.dp))
          .background(if (activeTab == AppointmentTab.UPCOMING) Color.White else Color.Transparent)
          .clickable { viewModel.setAppointmentTab(AppointmentTab.UPCOMING) }
          .padding(vertical = 9.dp)
          .testTag("tab_upcoming"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "Upcoming",
          fontSize = 13.sp,
          fontWeight = if (activeTab == AppointmentTab.UPCOMING) FontWeight.Bold else FontWeight.Medium,
          color = if (activeTab == AppointmentTab.UPCOMING) AppTeal else TextMuted
        )
      }

      Box(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(9.dp))
          .background(if (activeTab == AppointmentTab.PAST) Color.White else Color.Transparent)
          .clickable { viewModel.setAppointmentTab(AppointmentTab.PAST) }
          .padding(vertical = 9.dp)
          .testTag("tab_past"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "Past",
          fontSize = 13.sp,
          fontWeight = if (activeTab == AppointmentTab.PAST) FontWeight.Bold else FontWeight.Medium,
          color = if (activeTab == AppointmentTab.PAST) AppTeal else TextMuted
        )
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // Mini Calendar Strip
    Surface(
      color = Color.White,
      shape = RoundedCornerShape(18.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = currentMonthLabel,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          weekDays.forEach { (dayName, dateNum) ->
            val isSelected = dateNum == selectedDay

            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .clickable { viewModel.setSelectedCalendarDay(dateNum) }
                .padding(vertical = 4.dp, horizontal = 2.dp)
            ) {
              Text(
                text = dayName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight
              )

              Spacer(modifier = Modifier.height(6.dp))

              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) AppTeal else Color.Transparent),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "$dateNum",
                  fontSize = 13.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) Color.White else TextDark
                )
              }

              if (isSelected) {
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                  modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(AppTeal)
                )
              } else {
                Spacer(modifier = Modifier.height(7.dp))
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    if (filteredAppointments.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier = Modifier
              .size(60.dp)
              .clip(CircleShape)
              .background(BlueBadgeBg),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.EventAvailable,
              contentDescription = null,
              tint = BlueBadgeText,
              modifier = Modifier.size(30.dp)
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = if (activeTab == AppointmentTab.UPCOMING) "No upcoming appointments" else "No past appointments",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Schedule doctor visits, dental checkups, or lab tests for your parents.",
            fontSize = 13.sp,
            color = TextMuted,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = { showAddDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("empty_appointments_add_btn")
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Schedule Appointment", fontWeight = FontWeight.SemiBold)
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(filteredAppointments, key = { it.id }) { appt ->
          Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { viewModel.toggleAppointmentPast(appt.id) }
              .testTag("appointment_item_${appt.id}")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(BlueBadgeBg),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = when (appt.appointmentType) {
                    AppointmentType.LAB -> Icons.Default.Science
                    AppointmentType.DENTAL -> Icons.Default.MedicalServices
                    else -> Icons.Default.MedicalInformation
                  },
                  contentDescription = null,
                  tint = BlueBadgeText,
                  modifier = Modifier.size(22.dp)
                )
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    text = appt.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                  )
                  Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(6.dp)
                  ) {
                    Text(
                      text = appt.relatedParent,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = AppTeal,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }
                if (appt.doctorOrClinic.isNotBlank()) {
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = appt.doctorOrClinic,
                    fontSize = 12.sp,
                    color = TextDark
                  )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = appt.dateTimeDisplay,
                  fontSize = 12.sp,
                  color = TextMuted
                )
                if (appt.location.isNotBlank()) {
                  Spacer(modifier = Modifier.height(1.dp))
                  Text(
                    text = appt.location,
                    fontSize = 11.sp,
                    color = TextLight
                  )
                }
                if (appt.notes.isNotBlank()) {
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = appt.notes,
                    fontSize = 11.sp,
                    color = TextMuted
                  )
                }
              }

              IconButton(
                onClick = { viewModel.deleteAppointment(appt.id) },
                modifier = Modifier.size(48.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.DeleteOutline,
                  contentDescription = "Delete Appointment",
                  tint = TextLight,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    }
  }

  if (showAddDialog) {
    var title by remember { mutableStateOf("") }
    var doctor by remember { mutableStateOf("") }
    var dateTime by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var relatedParent by remember { mutableStateOf("Both") }
    var selectedType by remember { mutableStateOf(AppointmentType.DOCTOR) }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text("Schedule Appointment", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = {
              title = it
              if (it.isNotBlank()) titleError = false
            },
            label = { Text("Appointment Title *") },
            placeholder = { Text("e.g. Cardiology Checkup") },
            isError = titleError,
            supportingText = {
              if (titleError) Text("Please enter an appointment title")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = doctor,
            onValueChange = { doctor = it },
            label = { Text("Doctor or Clinic") },
            placeholder = { Text("e.g. City Hospital") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = dateTime,
            onValueChange = { dateTime = it },
            label = { Text("Date & Time *") },
            placeholder = { Text("e.g. Tomorrow • 10:30 AM") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location (Optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes (Optional)") },
            placeholder = { Text("e.g. Fasting required, bring lab reports") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Mom", "Dad", "Both").forEach { parent ->
              FilterChip(
                selected = relatedParent == parent,
                onClick = { relatedParent = parent },
                label = { Text("For $parent", fontSize = 11.sp) }
              )
            }
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AppointmentType.values().forEach { type ->
              FilterChip(
                selected = selectedType == type,
                onClick = { selectedType = type },
                label = { Text(type.label, fontSize = 11.sp) }
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (title.isBlank()) {
              titleError = true
            } else {
              viewModel.addAppointment(
                title = title,
                doctorOrClinic = doctor.ifBlank { "General Clinic" },
                dateTime = dateTime.ifBlank { "Upcoming" },
                location = location,
                type = selectedType,
                relatedParent = relatedParent,
                notes = notes
              )
              showAddDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = AppTeal)
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}
