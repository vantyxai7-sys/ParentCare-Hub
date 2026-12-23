package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CareTask
import com.example.model.CheckInOption
import com.example.model.MockupScreen
import com.example.model.TaskPriority
import com.example.model.TaskStatus
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun HomeScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val tasks by viewModel.tasks.collectAsState()
  val appointments by viewModel.appointments.collectAsState()
  val medications by viewModel.medications.collectAsState()
  val medicationLogs by viewModel.medicationLogs.collectAsState()
  val emergencyContacts by viewModel.emergencyContacts.collectAsState()
  val medicalProfiles by viewModel.medicalProfiles.collectAsState()
  val localEmergencyNumber by viewModel.localEmergencyNumber.collectAsState()
  val todayKey = viewModel.todayDateKey
  val context = androidx.compose.ui.platform.LocalContext.current
  val members by viewModel.members.collectAsState()
  val familyName by viewModel.familyName.collectAsState()
  val currentUser by viewModel.currentUser.collectAsState()

  val momCheckedIn by viewModel.momCheckedIn.collectAsState()
  val momCheckInOption by viewModel.momCheckInOption.collectAsState()
  val momLastUpdated by viewModel.momLastUpdated.collectAsState()
  val dadCheckedIn by viewModel.dadCheckedIn.collectAsState()
  val dadCheckInOption by viewModel.dadCheckInOption.collectAsState()
  val dadLastUpdated by viewModel.dadLastUpdated.collectAsState()

  val upcomingAppt = appointments.firstOrNull { !it.isPast }
  val activeMeds = remember(medications) { medications.filter { it.isActive } }
  val scheduledMedsCount = remember(activeMeds) {
    activeMeds
      .filter { it.frequency != com.example.model.MedicationFrequency.AS_NEEDED }
      .sumOf { it.targetParents.size }
  }
  val takenMedsTodayCount = remember(activeMeds, medicationLogs, todayKey) {
    val todayTaken = medicationLogs.filter {
      it.dateKey == todayKey && it.status == com.example.model.MedicationDoseStatus.TAKEN
    }
    activeMeds
      .filter { it.frequency != com.example.model.MedicationFrequency.AS_NEEDED }
      .sumOf { med ->
        med.targetParents.count { parent ->
          todayTaken.any { it.medicationId == med.id && it.parentName.equals(parent, ignoreCase = true) }
        }
      }
  }
  val lowStockMedsCount = remember(activeMeds) { activeMeds.count { it.isLowStock } }
  val sortedTasks = remember(tasks) {
    tasks.sortedWith(compareBy<CareTask> { it.status == TaskStatus.COMPLETED })
  }
  val pendingTasks = remember(tasks) {
    tasks.filter { it.status == TaskStatus.PENDING }
  }
  val highPriorityTask = pendingTasks.firstOrNull { it.priority == TaskPriority.HIGH }
  val parentNeedsHelp = momCheckInOption == CheckInOption.NEED_HELP ||
      dadCheckInOption == CheckInOption.NEED_HELP ||
      momCheckInOption == CheckInOption.PLEASE_CALL_ME ||
      dadCheckInOption == CheckInOption.PLEASE_CALL_ME

  val displayFamilyTitle = familyName.ifBlank {
    currentUser?.displayName?.split(" ")?.lastOrNull()?.let { "$it Family" } ?: "Set Up Your Family"
  }
  val memberCountSubtitle = when {
    members.isEmpty() -> "Tap to add parents & family members"
    members.size == 1 -> "1 Family Member"
    else -> "${members.size} Family Members"
  }
  val userInitial = currentUser?.displayName?.firstOrNull()?.uppercase() ?: "👤"

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .padding(horizontal = 20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
      // 1. Minimal Top Bar
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          IconButton(
            onClick = { viewModel.setShowMoreSheet(true) },
            modifier = Modifier
              .size(48.dp)
              .testTag("home_hamburger_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Menu,
              contentDescription = "Open menu",
              tint = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier.size(24.dp)
            )
          }

          Text(
            text = "ParentCare Hub",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.testTag("home_title")
          )

          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .clickable { viewModel.navigateTo(MockupScreen.PROFILE_SETTINGS) }
              .testTag("home_profile_avatar"),
            contentAlignment = Alignment.Center
          ) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = userInitial,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
              )
            }
          }
        }
      }

      // 2. Family Circle Summary Card
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.navigateTo(MockupScreen.FAMILY_MEMBERS) }
            .testTag("home_family_card")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(AmberBadgeBg),
              contentAlignment = Alignment.Center
            ) {
              Text(text = "👨‍👩‍👧‍👦", fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = displayFamilyTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = memberCountSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Icon(
              imageVector = Icons.Default.ChevronRight,
              contentDescription = "Manage family members",
              tint = TextLight,
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }

      // 3. Health Check-ins Section
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("home_todays_status_card")
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.FavoriteBorder,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Health Check-ins",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }

              Text(
                text = "Check In >",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { viewModel.navigateTo(MockupScreen.FAMILY_CHECKIN) }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
                  .testTag("home_checkin_link")
              )
            }

            HealthCheckInRow(
              parentName = "Mom",
              avatarEmoji = "👵🏻",
              avatarBg = Color(0xFFFFE8DC),
              isCheckedIn = momCheckedIn,
              option = momCheckInOption,
              lastUpdated = momLastUpdated,
              testTag = "home_mom_status_btn",
              onClick = {
                viewModel.setSelectedCheckInParent("Mom")
                viewModel.navigateTo(MockupScreen.FAMILY_CHECKIN)
              }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

            HealthCheckInRow(
              parentName = "Dad",
              avatarEmoji = "👴🏻",
              avatarBg = Color(0xFFE2E8F0),
              isCheckedIn = dadCheckedIn,
              option = dadCheckInOption,
              lastUpdated = dadLastUpdated,
              testTag = "home_dad_status_btn",
              onClick = {
                viewModel.setSelectedCheckInParent("Dad")
                viewModel.navigateTo(MockupScreen.FAMILY_CHECKIN)
              }
            )
          }
        }
      }

      // 4. Urgent Alert or AI Care Assistant Quick Action
      if (parentNeedsHelp || highPriorityTask != null) {
        item {
          val alertMessage = when {
            momCheckInOption == CheckInOption.NEED_HELP -> "Mom requested help during check-in"
            dadCheckInOption == CheckInOption.NEED_HELP -> "Dad requested help during check-in"
            momCheckInOption == CheckInOption.PLEASE_CALL_ME -> "Mom asked for a phone call"
            dadCheckInOption == CheckInOption.PLEASE_CALL_ME -> "Dad asked for a phone call"
            else -> "High priority: ${highPriorityTask?.title} (Due ${highPriorityTask?.dueDate})"
          }

          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                if (parentNeedsHelp) viewModel.navigateTo(MockupScreen.FAMILY_CHECKIN)
                else viewModel.navigateTo(MockupScreen.TASKS)
              }
              .testTag("home_attention_card")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(RedAttentionBg),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.ErrorOutline,
                  contentDescription = null,
                  tint = RedAttentionText,
                  modifier = Modifier.size(20.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Attention",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = RedAttentionText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = alertMessage,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }

              Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextLight,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      // 5. Upcoming Appointment Preview
      item {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Upcoming Appointment",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )

            Text(
              text = "View All >",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { viewModel.navigateTo(MockupScreen.APPOINTMENTS) }
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("home_view_all_appointments")
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { viewModel.navigateTo(MockupScreen.APPOINTMENTS) }
              .testTag("home_upcoming_appointment_card")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(BlueBadgeBg),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.CalendarToday,
                  contentDescription = null,
                  tint = BlueBadgeText,
                  modifier = Modifier.size(18.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                if (upcomingAppt != null) {
                  Text(
                    text = upcomingAppt.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "${upcomingAppt.doctorOrClinic} • ${upcomingAppt.dateTimeDisplay}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                } else {
                  Text(
                    text = "No upcoming appointments",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "Tap to schedule a doctor visit or lab test",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                  )
                }
              }

              Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextLight,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      // 5b. Medications Summary Card
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.navigateTo(MockupScreen.MEDICATIONS) }
            .testTag("home_medications_card")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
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

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Text(
                  text = "Medications",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                if (lowStockMedsCount > 0) {
                  Surface(
                    color = RedAttentionBg,
                    shape = RoundedCornerShape(6.dp)
                  ) {
                    Text(
                      text = "$lowStockMedsCount low",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.SemiBold,
                      color = RedAttentionText,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = when {
                  activeMeds.isEmpty() -> "Tap to set up Mom & Dad's reminders"
                  scheduledMedsCount == 0 -> "${activeMeds.size} as-needed medication(s)"
                  else -> "$takenMedsTodayCount of $scheduledMedsCount doses taken today"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (activeMeds.isEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            Icon(
              imageVector = Icons.Default.ChevronRight,
              contentDescription = "Open medications",
              tint = TextLight,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      // 5c. Emergency & Medical Info Card
      item {
        val savedCardsCount = remember(medicalProfiles) { medicalProfiles.count { it.hasAnyInfo } }
        val primaryContact = remember(emergencyContacts) { emergencyContacts.firstOrNull { it.isPrimary } ?: emergencyContacts.firstOrNull() }
        val quickDialNumber = primaryContact?.phone?.takeIf { it.isNotBlank() } ?: localEmergencyNumber.takeIf { it.isNotBlank() }

        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, RedAttentionText.copy(alpha = 0.25f)),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.navigateTo(MockupScreen.EMERGENCY_INFO) }
            .testTag("home_emergency_card")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(RedAttentionBg),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Emergency,
                contentDescription = null,
                tint = RedAttentionText,
                modifier = Modifier.size(20.dp)
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Emergency & Medical Info",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = when {
                  emergencyContacts.isEmpty() && savedCardsCount == 0 ->
                    "Add quick-dial numbers & parent medical cards"
                  else ->
                    "${emergencyContacts.size} contact(s) • $savedCardsCount of 2 medical cards"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (emergencyContacts.isEmpty() && savedCardsCount == 0) {
                  RedAttentionText
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            if (quickDialNumber != null) {
              IconButton(
                onClick = {
                  runCatching {
                    context.startActivity(
                      android.content.Intent(
                        android.content.Intent.ACTION_DIAL,
                        android.net.Uri.parse("tel:$quickDialNumber")
                      )
                    )
                  }
                },
                modifier = Modifier
                  .size(48.dp)
                  .testTag("home_emergency_quick_dial_btn")
              ) {
                Icon(
                  imageVector = Icons.Default.Call,
                  contentDescription = if (primaryContact != null) "Call ${primaryContact.name}" else "Call $quickDialNumber",
                  tint = RedAttentionText,
                  modifier = Modifier.size(20.dp)
                )
              }
            } else {
              Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open emergency info",
                tint = TextLight,
                modifier = Modifier
                  .padding(end = 8.dp)
                  .size(18.dp)
              )
            }
          }
        }
      }

      // 6. Scheduled Tasks Section Header
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("home_tasks_card"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Scheduled Tasks",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              color = if (pendingTasks.isNotEmpty()) OrangeBadgeBg else GreenBadgeBg,
              shape = RoundedCornerShape(10.dp)
            ) {
              Text(
                text = "${pendingTasks.size} Pending",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (pendingTasks.isNotEmpty()) OrangeBadgeText else GreenBadgeText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "+ Add Task",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { viewModel.navigateTo(MockupScreen.TASK_ENTRY) }
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("home_add_task_link")
            )

            if (tasks.isNotEmpty()) {
              Text(
                text = "All >",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { viewModel.navigateTo(MockupScreen.TASKS) }
                  .padding(horizontal = 6.dp, vertical = 6.dp)
              )
            }
          }
        }
      }

      // Scheduled Tasks List or Clean Empty State
      if (sortedTasks.isEmpty()) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                  .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircleOutline,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(24.dp)
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "No scheduled tasks yet",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Add medications, errands, or reminders to keep family care organized.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(14.dp))
              FilledTonalButton(
                onClick = { viewModel.navigateTo(MockupScreen.TASK_ENTRY) },
                colors = ButtonDefaults.filledTonalButtonColors(
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Add,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add First Task", fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }
      } else {
        items(sortedTasks.take(6), key = { it.id }) { task ->
          ScheduledTaskRowCard(
            task = task,
            onToggle = { viewModel.toggleTaskCompletion(task.id) }
          )
        }
      }

      // 7. AI Care Assistant Quick Card (shown when no urgent alert card was needed above)
      if (!parentNeedsHelp && highPriorityTask == null) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { viewModel.navigateTo(MockupScreen.AI_ASSISTANT) }
              .testTag("home_ai_assistant_card")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(PurpleSparkleBg),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = null,
                  tint = PurpleSparkle,
                  modifier = Modifier.size(20.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "AI Care Assistant",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "Ask for a personalized summary or care advice",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextLight,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HealthCheckInRow(
  parentName: String,
  avatarEmoji: String,
  avatarBg: Color,
  isCheckedIn: Boolean,
  option: CheckInOption?,
  lastUpdated: String,
  testTag: String,
  onClick: () -> Unit
) {
  val (statusBg, statusText, statusLabel) = when {
    !isCheckedIn -> Triple(AppSurfaceVariant, TextMuted, "Awaiting check-in")
    option == CheckInOption.NEED_HELP -> Triple(RedAttentionBg, RedAttentionText, "Needs help")
    option == CheckInOption.PLEASE_CALL_ME -> Triple(AmberBadgeBg, AmberBadgeText, "Call requested")
    else -> Triple(MintBg, MintText, "Doing good")
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable { onClick() }
      .padding(vertical = 8.dp, horizontal = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(CircleShape)
        .background(avatarBg),
      contentAlignment = Alignment.Center
    ) {
      Text(text = avatarEmoji, fontSize = 20.sp)
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = parentName,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = if (isCheckedIn) "Updated: $lastUpdated" else "Tap to record today's check-in",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    Surface(
      color = statusBg,
      shape = RoundedCornerShape(10.dp)
    ) {
      Text(
        text = statusLabel,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = statusText,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
      )
    }
  }
}

@Composable
private fun ScheduledTaskRowCard(
  task: CareTask,
  onToggle: () -> Unit
) {
  val isCompleted = task.status == TaskStatus.COMPLETED
  val (priorityBg, priorityText) = when (task.priority) {
    TaskPriority.HIGH -> Pair(OrangeBadgeBg, OrangeBadgeText)
    TaskPriority.NORMAL -> Pair(BlueBadgeBg, BlueBadgeText)
    TaskPriority.LOW -> Pair(AppSurfaceVariant, TextMuted)
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onToggle() }
      .testTag("home_task_item_${task.id}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(22.dp)
          .clip(CircleShape)
          .background(if (isCompleted) MaterialTheme.colorScheme.primary else Color.Transparent)
          .border(
            width = 2.dp,
            color = if (isCompleted) MaterialTheme.colorScheme.primary else Color(0xFFCBD5E1),
            shape = CircleShape
          ),
        contentAlignment = Alignment.Center
      ) {
        if (isCompleted) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Completed",
            tint = Color.White,
            modifier = Modifier.size(14.dp)
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = task.title,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = if (isCompleted) TextMuted else MaterialTheme.colorScheme.onSurface,
          textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = "${task.assignedToName} • Due ${task.dueDate}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Surface(
        color = priorityBg,
        shape = RoundedCornerShape(8.dp)
      ) {
        Text(
          text = task.priority.label,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = priorityText,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }
    }
  }
}
