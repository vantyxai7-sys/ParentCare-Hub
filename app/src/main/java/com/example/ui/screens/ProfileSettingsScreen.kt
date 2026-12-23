package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.auth.GoogleAuthHelper
import com.example.model.MockupScreen
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun ProfileSettingsScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  val currentUser by viewModel.currentUser.collectAsState()
  val familyName by viewModel.familyName.collectAsState()
  val selectedPlan by viewModel.selectedPlanName.collectAsState()

  var isSigningIn by remember { mutableStateOf(false) }
  var showEditFamilyDialog by remember { mutableStateOf(false) }
  var showHelpDialog by remember { mutableStateOf(false) }
  var showResetConfirmDialog by remember { mutableStateOf(false) }

  val isSignedIn = currentUser != null
  val displayName = currentUser?.displayName ?: familyName.ifBlank { "Family Care Coordinator" }
  val email = currentUser?.email ?: "Sign in with Google to sync across devices"
  val avatarInitial = currentUser?.displayName?.firstOrNull()?.uppercase() ?: "👤"

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White)
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // Top Header: Back Arrow, Profile & Settings
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = { viewModel.navigateTo(MockupScreen.HOME) },
        modifier = Modifier.testTag("profile_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = TextDark
        )
      }

      Spacer(modifier = Modifier.weight(1f))

      Text(
        text = "Profile & Settings",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.testTag("profile_title")
      )

      Spacer(modifier = Modifier.weight(1f))
      Spacer(modifier = Modifier.size(48.dp))
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Profile Card Header
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(80.dp)
          .clip(CircleShape)
          .background(AppTealContainer)
          .border(2.dp, AppTeal, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = avatarInitial,
          fontSize = 32.sp,
          fontWeight = FontWeight.Bold,
          color = AppTeal
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = displayName,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.testTag("profile_display_name")
      )

      Spacer(modifier = Modifier.height(3.dp))

      Text(
        text = email,
        fontSize = 13.sp,
        color = TextMuted,
        modifier = Modifier.testTag("profile_email")
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Edit Family Name",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppTeal,
        modifier = Modifier
          .clickable { showEditFamilyDialog = true }
          .padding(4.dp)
          .testTag("profile_edit_family_btn")
      )

      Spacer(modifier = Modifier.height(8.dp))

      if (isSignedIn) {
        Surface(
          color = GreenBadgeBg,
          shape = RoundedCornerShape(12.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = GreenBadgeText,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Google Account Connected",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = GreenBadgeText
            )
          }
        }
      } else {
        Button(
          onClick = {
            isSigningIn = true
            GoogleAuthHelper.onGoogleSignInClicked(
              context = context,
              credentialManager = credentialManager,
              onAuthSuccess = {
                isSigningIn = false
                Toast.makeText(context, "Signed in with Google successfully!", Toast.LENGTH_SHORT).show()
              },
              onAuthError = { errorMsg ->
                isSigningIn = false
                Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
              },
              scope = coroutineScope,
              onAuthCancelled = { isSigningIn = false }
            )
          },
          enabled = !isSigningIn,
          colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFF1F5F9),
            contentColor = TextDark
          ),
          border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(horizontal = 24.dp)
            .testTag("google_sign_in_btn")
        ) {
          if (isSigningIn) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = AppTeal,
              strokeWidth = 2.dp
            )
          } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("G", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF4285F4))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Sign in with Google", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Settings Menu Items
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      ProfileMenuItem(
        icon = Icons.Default.Group,
        title = "Family Management",
        badgeText = null,
        onClick = { viewModel.navigateTo(MockupScreen.FAMILY_MEMBERS) },
        testTag = "menu_family_mgmt"
      )

      ProfileMenuItem(
        icon = Icons.Default.CreditCard,
        title = "Subscription Plan",
        badgeText = selectedPlan,
        onClick = { viewModel.navigateTo(MockupScreen.SUBSCRIPTION_PLANS) },
        testTag = "menu_subscription"
      )

      ProfileMenuItem(
        icon = Icons.Default.Notifications,
        title = "Notifications",
        badgeText = null,
        onClick = { viewModel.navigateTo(MockupScreen.NOTIFICATIONS) },
        testTag = "menu_notifications"
      )

      ProfileMenuItem(
        icon = Icons.Default.Shield,
        title = "Privacy Policy & Data Handling",
        badgeText = null,
        onClick = { viewModel.openPrivacyPolicy(MockupScreen.PROFILE_SETTINGS) },
        testTag = "menu_privacy"
      )

      ProfileMenuItem(
        icon = Icons.AutoMirrored.Filled.HelpOutline,
        title = "Help & Support",
        badgeText = null,
        onClick = { showHelpDialog = true },
        testTag = "menu_help"
      )

      ProfileMenuItem(
        icon = Icons.Default.DeleteForever,
        title = "Reset Local Data",
        badgeText = null,
        onClick = { showResetConfirmDialog = true },
        testTag = "menu_reset_data"
      )

      ProfileMenuItem(
        icon = Icons.AutoMirrored.Filled.ExitToApp,
        title = if (isSignedIn) "Sign Out" else "Back to Welcome",
        badgeText = null,
        onClick = {
          if (isSignedIn) {
            viewModel.prepareSignOut()
            GoogleAuthHelper.signOut(
              credentialManager = credentialManager,
              scope = coroutineScope,
              onSignOutComplete = {
                Toast.makeText(context, "Signed out", Toast.LENGTH_SHORT).show()
                viewModel.navigateTo(MockupScreen.WELCOME)
              }
            )
          } else {
            viewModel.navigateTo(MockupScreen.WELCOME)
          }
        },
        testTag = "menu_logout"
      )
    }

    Spacer(modifier = Modifier.height(28.dp))
  }

  if (showEditFamilyDialog) {
    var nameInput by remember { mutableStateOf(familyName) }
    var nameError by remember { mutableStateOf(false) }
    AlertDialog(
      onDismissRequest = { showEditFamilyDialog = false },
      title = { Text("Family Circle Name", fontWeight = FontWeight.Bold) },
      text = {
        OutlinedTextField(
          value = nameInput,
          onValueChange = {
            nameInput = it
            if (it.isNotBlank()) nameError = false
          },
          label = { Text("Family Name") },
          placeholder = { Text("e.g. Miller Family") },
          isError = nameError,
          supportingText = {
            if (nameError) Text("Please enter a family name")
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      },
      confirmButton = {
        Button(
          onClick = {
            if (nameInput.isBlank()) {
              nameError = true
            } else {
              viewModel.updateFamilyName(nameInput)
              Toast.makeText(context, "Family name updated", Toast.LENGTH_SHORT).show()
              showEditFamilyDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = AppTeal)
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showEditFamilyDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  if (showResetConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showResetConfirmDialog = false },
      title = { Text("Reset Local Data?", fontWeight = FontWeight.Bold) },
      text = {
        Text(
          "This will permanently clear all parental tasks, appointment details, health check-in logs, medication schedules, dose logs, emergency contacts, medical info cards, family members, documents, and notifications stored on this device.",
          fontSize = 14.sp,
          lineHeight = 20.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.resetPersonalAccountData()
            showResetConfirmDialog = false
            Toast.makeText(context, "All local data cleared", Toast.LENGTH_SHORT).show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
        ) {
          Text("Reset Data")
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirmDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  if (showHelpDialog) {
    AlertDialog(
      onDismissRequest = { showHelpDialog = false },
      title = { Text("Help & Support", fontWeight = FontWeight.Bold) },
      text = {
        Text(
          "• Add parents and caregivers under Family Management.\n" +
              "• Use Tasks & Calendar to coordinate appointments and daily chores.\n" +
              "• Ask the AI Care Assistant for personalized summaries anytime.",
          fontSize = 14.sp,
          lineHeight = 20.sp
        )
      },
      confirmButton = {
        Button(
          onClick = { showHelpDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = AppTeal)
        ) {
          Text("Close")
        }
      }
    )
  }
}

@Composable
private fun ProfileMenuItem(
  icon: ImageVector,
  title: String,
  badgeText: String?,
  onClick: () -> Unit,
  testTag: String
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .padding(vertical = 14.dp, horizontal = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = TextDark,
      modifier = Modifier.size(22.dp)
    )

    Spacer(modifier = Modifier.width(16.dp))

    Text(
      text = title,
      fontSize = 15.sp,
      fontWeight = FontWeight.Medium,
      color = TextDark,
      modifier = Modifier.weight(1f)
    )

    if (badgeText != null) {
      Surface(
        color = GreenBadgeBg,
        shape = RoundedCornerShape(8.dp)
      ) {
        Text(
          text = badgeText,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = GreenBadgeText,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
    }

    Icon(
      imageVector = Icons.Default.ChevronRight,
      contentDescription = null,
      tint = TextLight,
      modifier = Modifier.size(18.dp)
    )
  }
}
