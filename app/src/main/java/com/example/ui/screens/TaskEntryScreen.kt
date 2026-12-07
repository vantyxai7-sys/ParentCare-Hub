package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MockupScreen
import com.example.model.TaskPriority
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * TaskEntryScreen Composable
 * Provides text fields for title and date, plus customizable family member assignment and priority,
 * and a Save button to insert a new parental task into the Room database.
 */
@Composable
fun TaskEntryScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier,
  onNavigateBack: () -> Unit = { viewModel.navigateTo(MockupScreen.TASKS) }
) {
  val members by viewModel.members.collectAsState()
  val currentUser by viewModel.currentUser.collectAsState()

  val defaultToday = remember {
    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
  }
  val defaultAssignee = remember(members, currentUser) {
    members.firstOrNull()?.name
      ?: currentUser?.displayName?.split(" ")?.firstOrNull()
      ?: "Me"
  }

  var title by remember { mutableStateOf("") }
  var date by remember { mutableStateOf(defaultToday) }
  var assignTo by remember(defaultAssignee) { mutableStateOf(defaultAssignee) }
  var relatedParent by remember { mutableStateOf("Both") }
  var priority by remember { mutableStateOf(TaskPriority.NORMAL) }
  var notes by remember { mutableStateOf("") }
  var titleError by remember { mutableStateOf(false) }

  val assigneeSuggestions = remember(members, currentUser) {
    val customNames = members.map { it.name }
    val selfName = currentUser?.displayName?.split(" ")?.firstOrNull() ?: "Me"
    (listOf(selfName, "Mom", "Dad") + customNames).distinct()
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White)
      .navigationBarsPadding()
      .imePadding()
      .padding(horizontal = 20.dp)
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Column {
      Spacer(modifier = Modifier.height(10.dp))

      // Top Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onNavigateBack,
          modifier = Modifier.testTag("task_entry_back_btn")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = TextDark
          )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
          text = "New Care Task",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark,
          modifier = Modifier.testTag("task_entry_screen_title")
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.size(48.dp))
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 1. Task Title Text Field (Required)
      Text(
        text = "Task Title *",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it
          if (it.isNotBlank()) titleError = false
        },
        placeholder = { Text("e.g. Buy groceries, Pick up prescription", color = TextLight, fontSize = 14.sp) },
        isError = titleError,
        supportingText = {
          if (titleError) {
            Text("Please enter a task title", color = MaterialTheme.colorScheme.error)
          }
        },
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = AppTeal,
          unfocusedBorderColor = AppBorder,
          focusedContainerColor = Color(0xFFFAFAFA),
          unfocusedContainerColor = Color(0xFFFAFAFA)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("task_entry_title_input")
      )

      Spacer(modifier = Modifier.height(10.dp))

      // 2. Due Date Text Field (Required)
      Text(
        text = "Due Date *",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = date,
        onValueChange = { date = it },
        placeholder = { Text("e.g. Today, Tomorrow, or May 15", color = TextLight, fontSize = 14.sp) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.CalendarToday,
            contentDescription = null,
            tint = AppTeal,
            modifier = Modifier.size(18.dp)
          )
        },
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = AppTeal,
          unfocusedBorderColor = AppBorder,
          focusedContainerColor = Color(0xFFFAFAFA),
          unfocusedContainerColor = Color(0xFFFAFAFA)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("task_entry_date_input")
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 3. Assign To (TextField + Quick Suggestions from User's Family Circle)
      Text(
        text = "Assign to Family Member",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = assignTo,
        onValueChange = { assignTo = it },
        placeholder = { Text("Enter family member name", color = TextLight, fontSize = 14.sp) },
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = AppTeal,
          unfocusedBorderColor = AppBorder,
          focusedContainerColor = Color(0xFFFAFAFA),
          unfocusedContainerColor = Color(0xFFFAFAFA)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("task_entry_assignee_input")
      )

      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        assigneeSuggestions.take(4).forEach { member ->
          val isSelected = assignTo.equals(member, ignoreCase = true)
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (isSelected) AppTeal else Color(0xFFF1F5F9),
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              if (isSelected) AppTeal else AppBorder
            ),
            modifier = Modifier
              .weight(1f)
              .clickable {
                assignTo = member
                relatedParent = if (member == "Mom" || member == "Dad") member else "Both"
              }
              .testTag("task_entry_assign_$member")
          ) {
            Box(
              modifier = Modifier.padding(vertical = 8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = member,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else TextDark,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 4. Priority Selection
      Text(
        text = "Priority Level",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        TaskPriority.values().forEach { prio ->
          val isSelected = priority == prio
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) AppTealContainer else Color(0xFFFAFAFA),
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              if (isSelected) AppTeal else AppBorder
            ),
            modifier = Modifier
              .weight(1f)
              .clickable { priority = prio }
              .testTag("task_entry_priority_${prio.name.lowercase()}")
          ) {
            Row(
              modifier = Modifier.padding(vertical = 10.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              if (isSelected) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = null,
                  tint = AppTeal,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
              }
              Text(
                text = prio.label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) AppTeal else TextMuted
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 5. Notes (Optional)
      Text(
        text = "Notes (Optional)",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        placeholder = { Text("Additional instructions or reminder notes...", color = TextLight, fontSize = 14.sp) },
        shape = RoundedCornerShape(12.dp),
        minLines = 2,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = AppTeal,
          unfocusedBorderColor = AppBorder,
          focusedContainerColor = Color(0xFFFAFAFA),
          unfocusedContainerColor = Color(0xFFFAFAFA)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("task_entry_notes_input")
      )

      Spacer(modifier = Modifier.height(24.dp))
    }

    // Save Button to insert new task into Room database
    Button(
      onClick = {
        if (title.isBlank()) {
          titleError = true
        } else {
          viewModel.addTask(
            title = title.trim(),
            assignTo = assignTo.trim().ifBlank { "Me" },
            relatedParent = relatedParent,
            dueDate = date.ifBlank { defaultToday }.trim(),
            priority = priority,
            notes = notes.trim()
          )
        }
      },
      colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .padding(bottom = 12.dp)
        .testTag("save_task_button")
    ) {
      Text(
        text = "Save Task",
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White
      )
    }
  }
}
