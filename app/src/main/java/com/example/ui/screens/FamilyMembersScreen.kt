package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MemberRole
import com.example.model.MockupScreen
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyMembersScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val members by viewModel.members.collectAsState()
  var showAddMemberDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBg)
      .navigationBarsPadding()
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag("family_members_screen")
  ) {
    // Top bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 4.dp, bottom = 16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = { viewModel.navigateTo(MockupScreen.HOME) },
        modifier = Modifier
          .size(48.dp)
          .testTag("family_members_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = TextDark
        )
      }

      Text(
        text = "Family Members",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        fontSize = 17.sp
      )

      IconButton(
        onClick = { showAddMemberDialog = true },
        modifier = Modifier
          .size(48.dp)
          .testTag("family_members_add_btn")
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = "Add Member",
          tint = AppTeal
        )
      }
    }

    if (members.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .background(AppTealContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.GroupAdd,
              contentDescription = null,
              tint = AppTeal,
              modifier = Modifier.size(32.dp)
            )
          }
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "Build Your Family Circle",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Add your parents, siblings, or caregivers so you can assign tasks and coordinate daily care.",
            fontSize = 13.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
          )
          Spacer(modifier = Modifier.height(18.dp))
          Button(
            onClick = { showAddMemberDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("empty_family_add_btn")
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Family Member", fontWeight = FontWeight.SemiBold)
          }
        }
      }
    } else {
      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        items(members, key = { it.id }) { member ->
          val emoji = when (member.role) {
            MemberRole.MOTHER -> "👵"
            MemberRole.FATHER -> "👴"
            MemberRole.SON_COORDINATOR -> "🧔"
            MemberRole.DAUGHTER_COORDINATOR -> "👩"
            else -> "👤"
          }

          val avatarBg = when (member.role) {
            MemberRole.MOTHER -> MintBg
            MemberRole.FATHER -> BlueBadgeBg
            MemberRole.SON_COORDINATOR -> AmberBadgeBg
            MemberRole.DAUGHTER_COORDINATOR -> OrangeBadgeBg
            else -> MintBg
          }

          val hasPhone = member.phone.isNotBlank() && !member.phone.equals("No phone listed", ignoreCase = true)

          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, AppBorder, RoundedCornerShape(16.dp))
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(avatarBg),
                contentAlignment = Alignment.Center
              ) {
                Text(emoji, fontSize = 24.sp)
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = member.name,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = TextDark,
                  fontSize = 14.sp
                )
                Text(
                  text = "${member.role.title} • ${member.city}",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextMuted,
                  fontSize = 12.sp
                )
                Text(
                  text = member.phone,
                  style = MaterialTheme.typography.bodySmall,
                  color = TextMuted,
                  fontSize = 11.sp
                )
              }

              if (hasPhone) {
                IconButton(
                  onClick = {
                    runCatching {
                      context.startActivity(
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))
                      )
                    }
                  },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("call_member_${member.id}")
                ) {
                  Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Call ${member.name}",
                    tint = AppTeal,
                    modifier = Modifier.size(20.dp)
                  )
                }

                IconButton(
                  onClick = {
                    runCatching {
                      context.startActivity(
                        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${member.phone}"))
                      )
                    }
                  },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("sms_member_${member.id}")
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.Message,
                    contentDescription = "Message ${member.name}",
                    tint = BlueBadgeText,
                    modifier = Modifier.size(19.dp)
                  )
                }
              }

              IconButton(
                onClick = { viewModel.removeFamilyMember(member.id) },
                modifier = Modifier.size(48.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.DeleteOutline,
                  contentDescription = "Remove Member",
                  tint = TextLight,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }
    }
  }

  if (showAddMemberDialog) {
    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(MemberRole.MOTHER) }
    var nameError by remember { mutableStateOf(false) }

    AlertDialog(
      onDismissRequest = { showAddMemberDialog = false },
      title = { Text("Add Family Member", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = name,
            onValueChange = {
              name = it
              if (it.isNotBlank()) nameError = false
            },
            label = { Text("Name *") },
            placeholder = { Text("e.g. Mom, Dad, Alex") },
            isError = nameError,
            supportingText = {
              if (nameError) Text("Please enter a family member name")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("City / Location") },
            placeholder = { Text("e.g. Chicago") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            placeholder = { Text("e.g. +1 555-0100") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Text("Role", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf(
              Pair("Mom", MemberRole.MOTHER),
              Pair("Dad", MemberRole.FATHER),
              Pair("Coordinator", MemberRole.SON_COORDINATOR),
              Pair("Caregiver", MemberRole.RELATIVE)
            ).forEach { (label, role) ->
              FilterChip(
                selected = selectedRole == role,
                onClick = { selectedRole = role },
                label = { Text(label, fontSize = 11.sp) }
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (name.isBlank()) {
              nameError = true
            } else {
              viewModel.addFamilyMember(name, selectedRole, city, phone)
              showAddMemberDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = AppTeal)
        ) {
          Text("Add")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddMemberDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}
