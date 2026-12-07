package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.example.R
import com.example.model.MockupScreen
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun OnboardingScreen1(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  OnboardingTemplate(
    imageRes = R.drawable.onboarding_loop_daughter_1794300794329,
    title = "Keep Everyone\nin the Loop",
    subtitle = "Track tasks, appointments\nand daily updates.",
    activeDotIndex = 0,
    primaryButtonText = "Next",
    onPrimaryClick = { viewModel.navigateTo(MockupScreen.ONBOARDING_2) },
    showSkip = true,
    onSkipClick = { viewModel.navigateTo(MockupScreen.HOME) },
    testTagPrefix = "onboarding_1",
    modifier = modifier
  )
}

@Composable
fun OnboardingScreen2(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  OnboardingTemplate(
    imageRes = R.drawable.onboarding_checkin_father_1794300809520,
    title = "Simple Check-ins\nfor Parents",
    subtitle = "Let them share their\nstatus with a tap.",
    activeDotIndex = 1,
    primaryButtonText = "Next",
    onPrimaryClick = { viewModel.navigateTo(MockupScreen.ONBOARDING_3) },
    showSkip = true,
    onSkipClick = { viewModel.navigateTo(MockupScreen.HOME) },
    testTagPrefix = "onboarding_2",
    modifier = modifier
  )
}

@Composable
fun OnboardingScreen3(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  OnboardingTemplate(
    imageRes = R.drawable.onboarding_calendar_clock_1794300827143,
    title = "Never Miss\nan Important Date",
    subtitle = "Get reminders for\nappointments and more.",
    activeDotIndex = 2,
    primaryButtonText = "Get Started",
    onPrimaryClick = { viewModel.navigateTo(MockupScreen.SUCCESS_ALL_SET) },
    showSkip = false,
    onSkipClick = { viewModel.navigateTo(MockupScreen.HOME) },
    testTagPrefix = "onboarding_3",
    modifier = modifier
  )
}

@Composable
private fun OnboardingTemplate(
  imageRes: Int,
  title: String,
  subtitle: String,
  activeDotIndex: Int,
  primaryButtonText: String,
  onPrimaryClick: () -> Unit,
  showSkip: Boolean,
  onSkipClick: () -> Unit,
  testTagPrefix: String,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White)
      .navigationBarsPadding()
      .padding(horizontal = 28.dp, vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // 3D Illustration
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(300.dp),
      contentAlignment = Alignment.Center
    ) {
      Image(
        painter = painterResource(id = imageRes),
        contentDescription = title,
        modifier = Modifier
          .size(280.dp)
          .clip(RoundedCornerShape(24.dp)),
        contentScale = ContentScale.Fit
      )
    }

    // Title & Subtitle
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(horizontal = 8.dp)
    ) {
      Text(
        text = title,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        textAlign = TextAlign.Center,
        lineHeight = 32.sp
      )

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = subtitle,
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = TextMuted,
        textAlign = TextAlign.Center,
        lineHeight = 22.sp
      )

      Spacer(modifier = Modifier.height(28.dp))

      // Dots Indicator (4 dots)
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        for (i in 0 until 4) {
          if (i == activeDotIndex) {
            Box(
              modifier = Modifier
                .width(18.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(AppTeal)
            )
          } else {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFFCBD5E1))
            )
          }
        }
      }
    }

    // Bottom Action Buttons
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth()
    ) {
      Button(
        onClick = onPrimaryClick,
        colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("${testTagPrefix}_primary_btn")
      ) {
        Text(
          text = primaryButtonText,
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color.White
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (showSkip) {
        Text(
          text = "Skip",
          fontSize = 14.sp,
          fontWeight = FontWeight.Medium,
          color = TextMuted,
          modifier = Modifier
            .clickable { onSkipClick() }
            .padding(8.dp)
            .testTag("${testTagPrefix}_skip_btn")
        )
      } else {
        Spacer(modifier = Modifier.height(30.dp))
      }

      Spacer(modifier = Modifier.height(6.dp))
    }
  }
}
