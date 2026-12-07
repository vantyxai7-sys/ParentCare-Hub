package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.CheckInOption
import com.example.model.MockupScreen
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun FamilyCheckInScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val selectedParent by viewModel.selectedCheckInParent.collectAsStateWithLifecycle()
  val momOption by viewModel.momCheckInOption.collectAsStateWithLifecycle()
  val dadOption by viewModel.dadCheckInOption.collectAsStateWithLifecycle()
  val momLastUpdated by viewModel.momLastUpdated.collectAsStateWithLifecycle()
  val dadLastUpdated by viewModel.dadLastUpdated.collectAsStateWithLifecycle()
  val allLogs by viewModel.healthCheckInLogs.collectAsStateWithLifecycle()

  val activeOption = if (selectedParent == "Mom") momOption else dadOption
  val activeLastUpdated = if (selectedParent == "Mom") momLastUpdated else dadLastUpdated
  val parentLogs = remember(allLogs, selectedParent) {
    allLogs.filter { it.parentName.equals(selectedParent, ignoreCase = true) }
  }
  var checkInNote by remember(selectedParent) { mutableStateOf("") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White)
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 24.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Spacer(modifier = Modifier.height(6.dp))

    // Top Bar: Back Arrow, Family Check-in
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = { viewModel.navigateTo(MockupScreen.HOME) },
        modifier = Modifier
          .size(48.dp)
          .testTag("family_checkin_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = TextDark
        )
      }

      Spacer(modifier = Modifier.weight(1f))

      Text(
        text = "Family Check-in",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.testTag("family_checkin_title")
      )

      Spacer(modifier = Modifier.weight(1f))
      Spacer(modifier = Modifier.size(48.dp))
    }

    // Parent Switcher: Mom / Dad
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0xFFF1F5F9))
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      listOf("Mom", "Dad").forEach { parent ->
        val isSelected = selectedParent == parent
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(9.dp))
            .background(if (isSelected) Color.White else Color.Transparent)
            .clickable { viewModel.setSelectedCheckInParent(parent) }
            .padding(vertical = 10.dp)
            .testTag("checkin_select_${parent.lowercase()}"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = parent,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) AppTeal else TextMuted
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // 3D Parents Illustration with Floating Green Checkmark Badge
    Box(
      modifier = Modifier
        .size(190.dp)
        .clip(RoundedCornerShape(24.dp)),
      contentAlignment = Alignment.Center
    ) {
      Image(
        painter = painterResource(id = R.drawable.family_parents_checkin_1794300842666),
        contentDescription = "Mom and Dad smiling",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
      )

      if (activeOption != null) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp)
            .size(36.dp)
            .clip(CircleShape)
            .background(GreenCheck)
            .border(2.dp, Color.White, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Verified check-in",
            tint = Color.White,
            modifier = Modifier.size(22.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    Text(
      text = "How is $selectedParent today?",
      fontSize = 20.sp,
      fontWeight = FontWeight.Bold,
      color = TextDark,
      textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
      value = checkInNote,
      onValueChange = { checkInNote = it },
      placeholder = {
        Text(
          text = "Optional note (e.g. Took morning meds, feeling great)",
          color = TextLight,
          fontSize = 13.sp
        )
      },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AppTeal,
        unfocusedBorderColor = AppBorder,
        focusedContainerColor = Color(0xFFFAFAFA),
        unfocusedContainerColor = Color(0xFFFAFAFA)
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("checkin_note_input")
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Option 1: "I'm doing good 😊"
    CheckInActionCard(
      label = "I'm doing good 😊",
      isSelected = activeOption == CheckInOption.DOING_GOOD,
      onClick = { viewModel.submitParentCheckIn(selectedParent, CheckInOption.DOING_GOOD, checkInNote) },
      testTag = "checkin_doing_good"
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Option 2: "Please call me 📞"
    CheckInActionCard(
      label = "Please call me 📞",
      isSelected = activeOption == CheckInOption.PLEASE_CALL_ME,
      onClick = { viewModel.submitParentCheckIn(selectedParent, CheckInOption.PLEASE_CALL_ME, checkInNote) },
      testTag = "checkin_call_me"
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Option 3: "I need help ⚠️"
    CheckInActionCard(
      label = "I need help ⚠️",
      isSelected = activeOption == CheckInOption.NEED_HELP,
      onClick = { viewModel.submitParentCheckIn(selectedParent, CheckInOption.NEED_HELP, checkInNote) },
      testTag = "checkin_need_help"
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = "Last updated: $activeLastUpdated",
      fontSize = 12.sp,
      color = TextMuted
    )

    if (parentLogs.isNotEmpty()) {
      Spacer(modifier = Modifier.height(20.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.History,
          contentDescription = null,
          tint = AppTeal,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Recent Check-in Logs ($selectedParent)",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        parentLogs.take(5).forEach { log ->
          Surface(
            color = Color(0xFFF8FAFC),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("checkin_log_item_${log.id}")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = log.option.label,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = TextDark
                )
                if (log.notes.isNotBlank()) {
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = log.notes,
                    fontSize = 12.sp,
                    color = TextDark
                  )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = log.timestampDisplay,
                  fontSize = 11.sp,
                  color = TextMuted
                )
              }
              IconButton(
                onClick = { viewModel.deleteCheckInLog(log.id) },
                modifier = Modifier.size(48.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.DeleteOutline,
                  contentDescription = "Delete check-in log",
                  tint = TextLight,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))
  }
}

@Composable
private fun CheckInActionCard(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isSelected) MintBg else Color.White,
    border = androidx.compose.foundation.BorderStroke(
      1.5.dp,
      if (isSelected) AppTeal else AppBorder
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .testTag(testTag)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 15.dp, horizontal = 20.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = label,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (isSelected) MintText else TextDark
      )
    }
  }
}
