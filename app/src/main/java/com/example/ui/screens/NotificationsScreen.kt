package com.example.ui.screens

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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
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
import com.example.model.NotificationCategory
import com.example.model.NotificationIconType
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun NotificationsScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val notifications by viewModel.notifications.collectAsState()
  val filterCategory by viewModel.notificationFilter.collectAsState()

  val filteredNotifications = when (filterCategory) {
    NotificationCategory.ALL -> notifications
    else -> notifications.filter { it.category == filterCategory }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBg)
      .navigationBarsPadding()
      .padding(horizontal = 18.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // Top Header: Back Arrow, Notifications, Clear button
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      IconButton(
        onClick = { viewModel.navigateTo(MockupScreen.PROFILE_SETTINGS) },
        modifier = Modifier.testTag("notifications_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = TextDark
        )
      }

      Text(
        text = "Notifications",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.testTag("notifications_title")
      )

      if (notifications.isNotEmpty()) {
        IconButton(
          onClick = { viewModel.clearNotifications() },
          modifier = Modifier.testTag("notifications_clear_btn")
        ) {
          Icon(
            imageVector = Icons.Default.DeleteSweep,
            contentDescription = "Clear All",
            tint = TextMuted
          )
        }
      } else {
        Spacer(modifier = Modifier.size(48.dp))
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Filter Chips: All, Tasks, Appointments, Medications
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      NotificationCategory.values().forEach { cat ->
        val isSelected = filterCategory == cat
        Surface(
          color = if (isSelected) AppTealContainer else Color.White,
          shape = RoundedCornerShape(20.dp),
          border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) AppTeal else AppBorder
          ),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { viewModel.setNotificationFilter(cat) }
            .testTag("filter_notif_${cat.name.lowercase()}")
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = cat.label,
              fontSize = 13.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) OnAppTealContainer else TextMuted,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    if (filteredNotifications.isEmpty()) {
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
              .background(AmberBadgeBg),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.NotificationsNone,
              contentDescription = null,
              tint = YellowBell,
              modifier = Modifier.size(30.dp)
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "All caught up!",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Activity updates for your tasks, check-ins, and appointments will appear here.",
            fontSize = 13.sp,
            color = TextMuted,
            textAlign = TextAlign.Center
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(filteredNotifications, key = { it.id }) { notif ->
          Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("notification_item_${notif.id}")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              val (bgColor, iconTint, iconVector) = when (notif.iconType) {
                NotificationIconType.BELL -> Triple(AmberBadgeBg, YellowBell, Icons.Default.Notifications)
                NotificationIconType.CALENDAR -> Triple(BlueBadgeBg, InfoBlue, Icons.Default.CalendarToday)
                NotificationIconType.CHECK -> Triple(GreenBadgeBg, GreenCheck, Icons.Default.Check)
                NotificationIconType.INFO -> Triple(BlueBadgeBg, InfoBlue, Icons.Default.Info)
                NotificationIconType.MEDICATION -> Triple(AppTealContainer, AppTeal, Icons.Default.Medication)
              }

              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(bgColor),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = iconVector,
                  contentDescription = null,
                  tint = iconTint,
                  modifier = Modifier.size(20.dp)
                )
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = notif.title,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = TextDark
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = notif.timeDisplay,
                  fontSize = 12.sp,
                  color = TextMuted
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
