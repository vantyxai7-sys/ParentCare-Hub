package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun PrivacyPolicyScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  BackHandler {
    viewModel.closePrivacyPolicy()
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBg)
      .navigationBarsPadding()
      .padding(horizontal = 18.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // Top Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = { viewModel.closePrivacyPolicy() },
        modifier = Modifier
          .size(48.dp)
          .testTag("privacy_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = TextDark
        )
      }

      Spacer(modifier = Modifier.weight(1f))

      Text(
        text = "Privacy Policy",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.testTag("privacy_title")
      )

      Spacer(modifier = Modifier.weight(1f))
      Spacer(modifier = Modifier.size(48.dp))
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Intro Banner Card
      Surface(
        color = AppTealContainer,
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MintBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(Color.White),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = null,
              tint = AppTeal,
              modifier = Modifier.size(24.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "ParentCare Hub Privacy Commitment",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = OnAppTealContainer
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Effective Date: May 2025 • Designed with family-first privacy and minimal permissions.",
              fontSize = 12.sp,
              color = TextDark,
              lineHeight = 16.sp
            )
          }
        }
      }

      PrivacyPolicySection(
        icon = Icons.Default.PersonOutline,
        iconBg = BlueBadgeBg,
        iconTint = BlueBadgeText,
        title = "1. Information You Provide",
        body = "• Account Details (Optional): If you choose to sign in with Google via Android Credential Manager, we receive your Google display name, email address, and unique Firebase User ID.\n" +
            "• Care Coordination Data: Family circle names, family member names/roles/phone numbers you enter, parental tasks, due dates, daily check-in statuses, appointments, and document record metadata.\n" +
            "• Selected Photos: When you attach an image in Documents, ParentCare Hub uses the zero-permission Android Photo Picker so the app can access only the specific photo you select."
      )

      PrivacyPolicySection(
        icon = Icons.Default.CloudQueue,
        iconBg = MintBg,
        iconTint = AppTeal,
        title = "2. Local & Cloud Storage",
        body = "• On-Device Storage: Your parental tasks, appointment details, health check-in logs, medication schedules, dose history, emergency contacts, and parent medical info cards are stored locally in an app-private Room SQLite database for offline access, and your family profile, documents list, and notifications are saved in app-private storage.\n" +
            "• Cloud Sync: When signed in with Google, your family care profile (/users/{userId}) and parental tasks (/users/{userId}/tasks) sync over encrypted TLS connections to Google Cloud Firestore, protected by per-user Firebase security rules and App Check.\n" +
            "• No Shared Cloud Access: Other users cannot read, list, or modify your cloud-synced records."
      )

      PrivacyPolicySection(
        icon = Icons.Default.AutoAwesome,
        iconBg = PurpleSparkleBg,
        iconTint = PurpleSparkle,
        title = "3. AI Care Assistant, Voice & Web Search",
        body = "• When you send a chat message, start a live voice call, or transcribe speech in the AI Assistant, your text or microphone audio and relevant in-app care context are processed through Firebase AI Logic using Google Gemini models solely to generate your requested response.\n" +
            "• Optional Web Search Grounding: When Web Search mode is active, queries may use Google Search grounding to retrieve up-to-date public guidance with source links.\n" +
            "• Not Medical Advice: AI responses are strictly for care coordination and scheduling support. They are not a substitute for professional medical advice, diagnosis, or emergency care."
      )

      PrivacyPolicySection(
        icon = Icons.Default.VerifiedUser,
        iconBg = GreenBadgeBg,
        iconTint = GreenBadgeText,
        title = "4. Permissions & Third-Party Sharing",
        body = "• Minimal Permissions: ParentCare Hub uses Internet connectivity for Google Sign-In, Firestore sync, and the AI Assistant. Optional Microphone (RECORD_AUDIO) access is requested at runtime only if you tap Voice Call or Speech Transcription.\n" +
            "• No Ads & No Data Sales: We do not display third-party advertisements, sell your personal data, or share family records with data brokers."
      )

      PrivacyPolicySection(
        icon = Icons.Default.DeleteOutline,
        iconBg = AmberBadgeBg,
        iconTint = AmberBadgeText,
        title = "5. Your Controls & Data Deletion",
        body = "• Delete Items Anytime: Remove individual tasks, family members, appointments, or document records directly in each screen.\n" +
            "• Wipe Local Data: Open Profile & Settings → Reset Local Data to permanently erase all on-device records.\n" +
            "• Sign Out & Cloud Removal: Signing out stops cloud sync and clears synced cloud tasks from this device. Deleting tasks while signed in permanently removes them from Firestore.\n" +
            "• Privacy Support: For data deletion inquiries, contact privacy@parentcarehub.app."
      )

      Spacer(modifier = Modifier.height(4.dp))

      Button(
        onClick = { viewModel.closePrivacyPolicy() },
        colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("privacy_done_btn")
      ) {
        Text(
          text = "Done",
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color.White
        )
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

@Composable
private fun PrivacyPolicySection(
  icon: ImageVector,
  iconBg: Color,
  iconTint: Color,
  title: String,
  body: String
) {
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(16.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(iconBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = title,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = body,
        fontSize = 13.sp,
        color = TextMuted,
        lineHeight = 19.sp
      )
    }
  }
}
