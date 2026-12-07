package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.DeleteOutline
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
import com.example.model.MockupScreen
import com.example.model.TaskFilterTab
import com.example.model.TaskPriority
import com.example.model.TaskStatus
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun TasksScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val tasks by viewModel.tasks.collectAsState()
  val filterTab by viewModel.taskFilter.collectAsState()
  val currentUser by viewModel.currentUser.collectAsState()

  val selfFirstName = currentUser?.displayName?.split(" ")?.firstOrNull()?.lowercase() ?: "me"
  val isMyTask: (com.example.model.CareTask) -> Boolean = { task ->
    val assignee = task.assignedToName.trim().lowercase()
    assignee == "me" || assignee == selfFirstName
  }

  val pendingCount = tasks.count { it.status == TaskStatus.PENDING }
  val completedCount = tasks.count { it.status == TaskStatus.COMPLETED }
  val myTasksCount = tasks.count(isMyTask)
  val allCount = tasks.size

  val filteredTasks = when (filterTab) {
    TaskFilterTab.ALL -> tasks
    TaskFilterTab.PENDING -> tasks.filter { it.status == TaskStatus.PENDING }
    TaskFilterTab.COMPLETED -> tasks.filter { it.status == TaskStatus.COMPLETED }
    TaskFilterTab.MY_TASKS -> tasks.filter(isMyTask)
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBg)
      .padding(horizontal = 18.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // Header: Back Arrow, Tasks Title, (+) Add Button
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      IconButton(
        onClick = { viewModel.navigateTo(MockupScreen.HOME) },
        modifier = Modifier.testTag("tasks_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = TextDark
        )
      }

      Text(
        text = "Tasks",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.testTag("tasks_title")
      )

      IconButton(
        onClick = { viewModel.navigateTo(MockupScreen.TASK_ENTRY) },
        modifier = Modifier.testTag("tasks_add_btn")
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
            contentDescription = "Add Task",
            tint = AppTeal,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Filter Chips: All, Pending, Completed, My Tasks
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      TaskFilterChip(
        label = "All ($allCount)",
        selected = filterTab == TaskFilterTab.ALL,
        onClick = { viewModel.setTaskFilter(TaskFilterTab.ALL) },
        testTag = "filter_all"
      )

      TaskFilterChip(
        label = "Pending ($pendingCount)",
        selected = filterTab == TaskFilterTab.PENDING,
        onClick = { viewModel.setTaskFilter(TaskFilterTab.PENDING) },
        testTag = "filter_pending"
      )

      TaskFilterChip(
        label = "Completed ($completedCount)",
        selected = filterTab == TaskFilterTab.COMPLETED,
        onClick = { viewModel.setTaskFilter(TaskFilterTab.COMPLETED) },
        testTag = "filter_completed"
      )

      TaskFilterChip(
        label = "My Tasks ($myTasksCount)",
        selected = filterTab == TaskFilterTab.MY_TASKS,
        onClick = { viewModel.setTaskFilter(TaskFilterTab.MY_TASKS) },
        testTag = "filter_my_tasks"
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    if (filteredTasks.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .background(AppTealContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircleOutline,
              contentDescription = null,
              tint = AppTeal,
              modifier = Modifier.size(32.dp)
            )
          }
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "No tasks here yet",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Add a personal care task for your parents or family members to keep everyone organized.",
            fontSize = 13.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
          )
          Spacer(modifier = Modifier.height(18.dp))
          Button(
            onClick = { viewModel.navigateTo(MockupScreen.TASK_ENTRY) },
            colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("empty_tasks_add_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Create First Task", fontWeight = FontWeight.SemiBold)
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(filteredTasks, key = { it.id }) { task ->
          val isCompleted = task.status == TaskStatus.COMPLETED

          Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { viewModel.toggleTaskCompletion(task.id) }
              .testTag("task_item_${task.id}")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              // Radio Indicator
              Box(
                modifier = Modifier
                  .size(22.dp)
                  .clip(CircleShape)
                  .background(if (isCompleted) AppTeal else Color.Transparent)
                  .border(2.dp, if (isCompleted) AppTeal else Color(0xFFCBD5E1), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                if (isCompleted) {
                  Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = task.title,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isCompleted) TextMuted else TextDark
                )

                if (task.notes.isNotBlank()) {
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = task.notes,
                    fontSize = 12.sp,
                    color = TextMuted
                  )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Text(
                    text = "${task.assignedToName} • ${task.relatedParent}",
                    fontSize = 12.sp,
                    color = TextMuted
                  )

                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(Color(0xFFF1F5F9))
                      .padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.CalendarToday,
                      contentDescription = null,
                      tint = TextMuted,
                      modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = task.dueDate,
                      fontSize = 11.sp,
                      color = TextMuted
                    )
                  }
                }
              }

              // Priority Badge
              val (badgeBg, badgeText) = when (task.priority) {
                TaskPriority.HIGH -> Pair(OrangeBadgeBg, OrangeBadgeText)
                TaskPriority.NORMAL -> Pair(BlueBadgeBg, BlueBadgeText)
                TaskPriority.LOW -> Pair(Color(0xFFF1F5F9), TextMuted)
              }

              Surface(
                color = badgeBg,
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  text = task.priority.label,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = badgeText,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }

              IconButton(
                onClick = { viewModel.deleteTask(task.id) },
                modifier = Modifier.size(48.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.DeleteOutline,
                  contentDescription = "Delete Task",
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
}

@Composable
private fun TaskFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  Surface(
    color = if (selected) AppTealContainer else Color.White,
    shape = RoundedCornerShape(20.dp),
    border = androidx.compose.foundation.BorderStroke(
      1.dp,
      if (selected) AppTeal else AppBorder
    ),
    modifier = Modifier
      .clickable { onClick() }
      .testTag(testTag)
  ) {
    Text(
      text = label,
      fontSize = 12.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color = if (selected) OnAppTealContainer else TextMuted,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
    )
  }
}
