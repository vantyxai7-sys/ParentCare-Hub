package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MockupScreen
import com.example.ui.ParentCareViewModel
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {
  private var openMedicationsFromNotification by mutableStateOf(false)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    if (intent?.getStringExtra(com.example.notifications.MedicationReminderScheduler.EXTRA_OPEN_SCREEN) ==
      com.example.notifications.MedicationReminderScheduler.SCREEN_MEDICATIONS
    ) {
      openMedicationsFromNotification = true
    }
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        ParentCareApp(
          openMedicationsOnStart = openMedicationsFromNotification,
          onMedicationsDeepLinkHandled = { openMedicationsFromNotification = false }
        )
      }
    }
  }

  override fun onNewIntent(intent: android.content.Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (intent.getStringExtra(com.example.notifications.MedicationReminderScheduler.EXTRA_OPEN_SCREEN) ==
      com.example.notifications.MedicationReminderScheduler.SCREEN_MEDICATIONS
    ) {
      openMedicationsFromNotification = true
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentCareApp(
  viewModel: ParentCareViewModel = viewModel(),
  openMedicationsOnStart: Boolean = false,
  onMedicationsDeepLinkHandled: () -> Unit = {}
) {
  val currentScreen by viewModel.currentScreen.collectAsState()
  val showMoreSheet by viewModel.showMoreSheet.collectAsState()
  val syncErrorMessage by viewModel.syncErrorMessage.collectAsState()

  LaunchedEffect(openMedicationsOnStart) {
    if (openMedicationsOnStart) {
      viewModel.navigateTo(MockupScreen.MEDICATIONS)
      onMedicationsDeepLinkHandled()
    }
  }

  // Hardware Back Button returns to Home or parent screen
  BackHandler(
    enabled = currentScreen != MockupScreen.HOME && currentScreen != MockupScreen.WELCOME
  ) {
    when (currentScreen) {
      MockupScreen.ONBOARDING_2 -> viewModel.navigateTo(MockupScreen.ONBOARDING_1)
      MockupScreen.ONBOARDING_3 -> viewModel.navigateTo(MockupScreen.ONBOARDING_2)
      MockupScreen.ADD_TASK, MockupScreen.TASK_ENTRY -> viewModel.navigateTo(MockupScreen.TASKS)
      MockupScreen.NOTIFICATIONS, MockupScreen.SUBSCRIPTION_PLANS, MockupScreen.FAMILY_MEMBERS ->
        viewModel.navigateTo(MockupScreen.PROFILE_SETTINGS)
      MockupScreen.PRIVACY_POLICY -> viewModel.closePrivacyPolicy()
      else -> viewModel.navigateTo(MockupScreen.HOME)
    }
  }

  val showBottomBar = currentScreen in listOf(
    MockupScreen.HOME,
    MockupScreen.TASKS,
    MockupScreen.APPOINTMENTS,
    MockupScreen.DOCUMENTS
  )

  Scaffold(
    bottomBar = {
      if (showBottomBar) {
        Surface(
          color = Color.White,
          modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .border(1.dp, AppBorder)
            .testTag("bottom_navigation")
        ) {
          NavigationBar(
            containerColor = Color.White,
            contentColor = TextMuted,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
          ) {
            // 1. Home
            NavigationBarItem(
              selected = currentScreen == MockupScreen.HOME,
              onClick = { viewModel.navigateTo(MockupScreen.HOME) },
              icon = {
                Icon(
                  imageVector = if (currentScreen == MockupScreen.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                  contentDescription = "Home"
                )
              },
              label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
              colors = NavigationBarItemDefaults.colors(
                indicatorColor = Color.Transparent,
                selectedIconColor = AppTeal,
                selectedTextColor = AppTeal,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
              ),
              modifier = Modifier.testTag("nav_home")
            )

            // 2. Tasks
            NavigationBarItem(
              selected = currentScreen == MockupScreen.TASKS,
              onClick = { viewModel.navigateTo(MockupScreen.TASKS) },
              icon = {
                Icon(
                  imageVector = if (currentScreen == MockupScreen.TASKS) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                  contentDescription = "Tasks"
                )
              },
              label = { Text("Tasks", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
              colors = NavigationBarItemDefaults.colors(
                indicatorColor = Color.Transparent,
                selectedIconColor = AppTeal,
                selectedTextColor = AppTeal,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
              ),
              modifier = Modifier.testTag("nav_tasks")
            )

            // 3. Calendar (Appointments)
            NavigationBarItem(
              selected = currentScreen == MockupScreen.APPOINTMENTS,
              onClick = { viewModel.navigateTo(MockupScreen.APPOINTMENTS) },
              icon = {
                Icon(
                  imageVector = if (currentScreen == MockupScreen.APPOINTMENTS) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth,
                  contentDescription = "Calendar"
                )
              },
              label = { Text("Calendar", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
              colors = NavigationBarItemDefaults.colors(
                indicatorColor = Color.Transparent,
                selectedIconColor = AppTeal,
                selectedTextColor = AppTeal,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
              ),
              modifier = Modifier.testTag("nav_calendar")
            )

            // 4. Documents
            NavigationBarItem(
              selected = currentScreen == MockupScreen.DOCUMENTS,
              onClick = { viewModel.navigateTo(MockupScreen.DOCUMENTS) },
              icon = {
                Icon(
                  imageVector = if (currentScreen == MockupScreen.DOCUMENTS) Icons.Filled.Description else Icons.Outlined.Description,
                  contentDescription = "Documents"
                )
              },
              label = { Text("Documents", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
              colors = NavigationBarItemDefaults.colors(
                indicatorColor = Color.Transparent,
                selectedIconColor = AppTeal,
                selectedTextColor = AppTeal,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
              ),
              modifier = Modifier.testTag("nav_documents")
            )

            // 5. More
            NavigationBarItem(
              selected = showMoreSheet,
              onClick = { viewModel.setShowMoreSheet(true) },
              icon = {
                Icon(
                  imageVector = Icons.Outlined.MoreHoriz,
                  contentDescription = "More"
                )
              },
              label = { Text("More", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
              colors = NavigationBarItemDefaults.colors(
                indicatorColor = Color.Transparent,
                selectedIconColor = AppTeal,
                selectedTextColor = AppTeal,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
              ),
              modifier = Modifier.testTag("nav_more")
            )
          }
        }
      }
    },
    containerColor = AppBg,
    modifier = Modifier.fillMaxSize()
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(if (showBottomBar) innerPadding else PaddingValues(0.dp))
        .statusBarsPadding()
    ) {
      syncErrorMessage?.let { errMsg ->
        Surface(
          color = Color(0xFFFEF3C7),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.CloudOff,
              contentDescription = null,
              tint = Color(0xFFB45309),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = errMsg,
              fontSize = 12.sp,
              color = Color(0xFF92400E),
              modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { viewModel.dismissSyncError() }) {
              Text("Dismiss", fontSize = 12.sp, color = Color(0xFF92400E))
            }
          }
        }
      }

      Box(modifier = Modifier.weight(1f)) {
        when (currentScreen) {
          MockupScreen.WELCOME -> WelcomeScreen(viewModel = viewModel)
          MockupScreen.ONBOARDING_1 -> OnboardingScreen1(viewModel = viewModel)
          MockupScreen.ONBOARDING_2 -> OnboardingScreen2(viewModel = viewModel)
          MockupScreen.ONBOARDING_3 -> OnboardingScreen3(viewModel = viewModel)
          MockupScreen.HOME -> HomeScreen(viewModel = viewModel)
          MockupScreen.TASKS -> TasksScreen(viewModel = viewModel)
          MockupScreen.ADD_TASK -> AddTaskScreen(viewModel = viewModel)
          MockupScreen.TASK_ENTRY -> TaskEntryScreen(viewModel = viewModel)
          MockupScreen.APPOINTMENTS -> AppointmentsScreen(viewModel = viewModel)
          MockupScreen.FAMILY_CHECKIN -> FamilyCheckInScreen(viewModel = viewModel)
          MockupScreen.AI_ASSISTANT -> AiAssistantScreen(viewModel = viewModel)
          MockupScreen.DOCUMENTS -> DocumentsScreen(viewModel = viewModel)
          MockupScreen.NOTIFICATIONS -> NotificationsScreen(viewModel = viewModel)
          MockupScreen.PROFILE_SETTINGS -> ProfileSettingsScreen(viewModel = viewModel)
          MockupScreen.SUBSCRIPTION_PLANS -> SubscriptionPlansScreen(viewModel = viewModel)
          MockupScreen.SUCCESS_ALL_SET -> SuccessAllSetScreen(viewModel = viewModel)
          MockupScreen.FAMILY_MEMBERS -> FamilyMembersScreen(viewModel = viewModel)
          MockupScreen.PRIVACY_POLICY -> PrivacyPolicyScreen(viewModel = viewModel)
          MockupScreen.MEDICATIONS -> MedicationsScreen(viewModel = viewModel)
          MockupScreen.EMERGENCY_INFO -> EmergencyInfoScreen(viewModel = viewModel)
        }
      }
    }
  }

  // Production Quick Menu Sheet
  if (showMoreSheet) {
    ModalBottomSheet(
      onDismissRequest = { viewModel.setShowMoreSheet(false) },
      containerColor = Color.White,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll( androidx.compose.foundation.rememberScrollState() )
          .padding(horizontal = 20.dp, vertical = 12.dp)
      ) {
        Text(
          text = "ParentCare Hub Menu",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = TextDark
        )
        Text(
          text = "Quick access to all care tools",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
        Spacer(modifier = Modifier.height(14.dp))

        Text("CARE COORDINATION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AppTeal)
        MoreRowItem("Dashboard", "Today's check-ins, upcoming & pending tasks", "💚") {
          viewModel.navigateTo(MockupScreen.HOME)
        }
        MoreRowItem("New Care Task", "Create & assign a task for your family", "📝") {
          viewModel.navigateTo(MockupScreen.TASK_ENTRY)
        }
        MoreRowItem("Parent Check-In", "Record daily status for Mom or Dad", "👵🏻") {
          viewModel.navigateTo(MockupScreen.FAMILY_CHECKIN)
        }
        MoreRowItem("Appointments Calendar", "Schedule & track doctor or lab visits", "🩺") {
          viewModel.navigateTo(MockupScreen.APPOINTMENTS)
        }
        MoreRowItem("Medications & Reminders", "Track Mom & Dad's daily doses & alerts", "💊") {
          viewModel.navigateTo(MockupScreen.MEDICATIONS)
        }
        MoreRowItem("Emergency & Medical Info", "Quick-dial contacts & parent medical cards", "🚑") {
          viewModel.navigateTo(MockupScreen.EMERGENCY_INFO)
        }
        MoreRowItem("Family Documents", "Store prescriptions, reports & policies", "📄") {
          viewModel.navigateTo(MockupScreen.DOCUMENTS)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("AI & ACCOUNT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AppTeal)
        MoreRowItem("AI Care Assistant", "Personalized family care summaries & guidance", "✨") {
          viewModel.navigateTo(MockupScreen.AI_ASSISTANT)
        }
        MoreRowItem("Family Members", "Add or manage your family circle", "👨‍👩‍👧‍👦") {
          viewModel.navigateTo(MockupScreen.FAMILY_MEMBERS)
        }
        MoreRowItem("Notifications", "View recent task & check-in alerts", "🔔") {
          viewModel.navigateTo(MockupScreen.NOTIFICATIONS)
        }
        MoreRowItem("Subscription Plans", "Manage your family care plan", "👑") {
          viewModel.navigateTo(MockupScreen.SUBSCRIPTION_PLANS)
        }
        MoreRowItem("Profile & Settings", "Google account sync, privacy & preferences", "⚙️") {
          viewModel.navigateTo(MockupScreen.PROFILE_SETTINGS)
        }
        MoreRowItem("Privacy Policy", "How your family data is stored & protected", "🛡️") {
          viewModel.openPrivacyPolicy(currentScreen)
        }

        Spacer(modifier = Modifier.height(28.dp))
      }
    }
  }
}

@Composable
private fun MoreRowItem(
  title: String,
  subtitle: String,
  emoji: String,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(emoji, fontSize = 20.sp)
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark
      )
      Text(
        text = subtitle,
        fontSize = 11.sp,
        color = TextMuted
      )
    }
    Icon(
      imageVector = Icons.Default.ChevronRight,
      contentDescription = null,
      tint = TextLight,
      modifier = Modifier.size(16.dp)
    )
  }
}
