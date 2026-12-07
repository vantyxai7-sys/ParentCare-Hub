package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val members by viewModel.members.collectAsState()
  val currentUser by viewModel.currentUser.collectAsState()

  val defaultToday = remember {
    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
  }
  val assignOptions = remember(members, currentUser) {
    val customNames = members.map { it.name }
    val selfName = currentUser?.displayName?.split(" ")?.firstOrNull() ?: "Me"
    (listOf(selfName, "Mom", "Dad") + customNames).distinct()
  }
  val parentOptions = listOf("Dad", "Mom", "Both")

  var title by remember { mutableStateOf("") }
  var assignTo by remember(assignOptions) { mutableStateOf(assignOptions.firstOrNull() ?: "Me") }
  var relatedParent by remember { mutableStateOf("Both") }
  var dueDate by remember { mutableStateOf(defaultToday) }
  var selectedPriority by remember { mutableStateOf(TaskPriority.NORMAL) }
  var notes by remember { mutableStateOf("") }
  var titleError by remember { mutableStateOf(false) }

  var assignMenuExpanded by remember { mutableStateOf(false) }
  var parentMenuExpanded by remember { mutableStateOf(false) }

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

      // Top Header: Back Arrow, Add Task
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { viewModel.navigateTo(MockupScreen.TASKS) },
          modifier = Modifier.testTag("add_task_back_btn")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = TextDark
          )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
          text = "Add Task",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark,
          modifier = Modifier.testTag("add_task_title")
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.size(48.dp))
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 1. Task Title
      Text(
        text = "Task Title",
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
        isError = titleError,
        placeholder = { Text("Enter task title", color = TextLight, fontSize = 14.sp) },
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = AppTeal,
          unfocusedBorderColor = AppBorder,
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("add_task_title_input")
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 2. Assign To (Dropdown)
      Text(
        text = "Assign To",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark
      )
      Spacer(modifier = Modifier.height(6.dp))
      Box {
        Surface(
          shape = RoundedCornerShape(12.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
          color = Color.White,
          modifier = Modifier
            .fillMaxWidth()
            .clickable { assignMenuExpanded = true }
            .testTag("add_task_assign_dropdown")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .clip(CircleShape)
                  .background(Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = when (assignTo) {
                    "Mom" -> "👵🏻"
                    "Dad" -> "👴🏻"
                    else -> "👤"
                  },
                  fontSize = 15.sp
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = assignTo,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark
              )
            }

            Icon(
              imageVector = Icons.Default.KeyboardArrowDown,
              contentDescription = null,
              tint = TextMuted
            )
          }
        }

        DropdownMenu(
          expanded = assignMenuExpanded,
          onDismissRequest = { assignMenuExpanded = false }
        ) {
          assignOptions.forEach { option ->
            DropdownMenuItem(
              text = { Text(option) },
              onClick = {
                assignTo = option
                assignMenuExpanded = false
              }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 3. Related Parent (Dropdown)
      Text(
        text = "Related Parent",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark
      )
      Spacer(modifier = Modifier.height(6.dp))
      Box {
        Surface(
          shape = RoundedCornerShape(12.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
          color = Color.White,
          modifier = Modifier
            .fillMaxWidth()
            .clickable { parentMenuExpanded = true }
            .testTag("add_task_parent_dropdown")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .clip(CircleShape)
                  .background(Color(0xFFFFF0D9)),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = if (relatedParent == "Mom") "👵🏻" else "👴🏻",
                  fontSize = 15.sp
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = relatedParent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark
              )
            }

            Icon(
              imageVector = Icons.Default.KeyboardArrowDown,
              contentDescription = null,
              tint = TextMuted
            )
          }
        }

        DropdownMenu(
          expanded = parentMenuExpanded,
          onDismissRequest = { parentMenuExpanded = false }
        ) {
          parentOptions.forEach { parent ->
            DropdownMenuItem(
              text = { Text(parent) },
              onClick = {
                relatedParent = parent
                parentMenuExpanded = false
              }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 4. Due Date (Editable OutlinedTextField)
      Text(
        text = "Due Date",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark
      )
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = dueDate,
        onValueChange = { dueDate = it },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.CalendarToday,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
          )
        },
        placeholder = { Text("Enter due date", color = TextLight, fontSize = 14.sp) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = AppTeal,
          unfocusedBorderColor = AppBorder,
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("add_task_date_input")
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 5. Priority Segmented Toggle (Low, Normal, High)
      Text(
        text = "Priority",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        TaskPriority.values().forEach { priority ->
          val isSelected = selectedPriority == priority
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isSelected) AppTeal else Color(0xFFF8FAFC),
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              if (isSelected) AppTeal else AppBorder
            ),
            modifier = Modifier
              .weight(1f)
              .clickable { selectedPriority = priority }
              .testTag("priority_${priority.name.lowercase()}")
          ) {
            Box(
              modifier = Modifier.padding(vertical = 10.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = priority.label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else TextMuted
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 6. Notes (Optional)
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
        placeholder = { Text("Add any details or notes...", color = TextLight, fontSize = 14.sp) },
        shape = RoundedCornerShape(12.dp),
        minLines = 3,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = AppTeal,
          unfocusedBorderColor = AppBorder,
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("add_task_notes_input")
      )

      Spacer(modifier = Modifier.height(24.dp))
    }

    // Bottom Create Task Button
    Button(
      onClick = {
        if (title.isBlank()) {
          titleError = true
        } else {
          viewModel.addTask(
            title = title.trim(),
            assignTo = assignTo,
            relatedParent = relatedParent,
            dueDate = dueDate.ifBlank { defaultToday },
            priority = selectedPriority,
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
        .testTag("create_task_btn")
    ) {
      Text(
        text = "Create Task",
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White
      )
    }
  }
}
