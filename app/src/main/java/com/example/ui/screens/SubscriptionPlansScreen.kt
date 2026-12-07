package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.model.MockupScreen
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun SubscriptionPlansScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val selectedPlan by viewModel.selectedPlanName.collectAsState()
  val plans = viewModel.subscriptionPlans

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White)
      .navigationBarsPadding()
      .padding(horizontal = 18.dp),
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Column {
      Spacer(modifier = Modifier.height(10.dp))

      // Top Header: Back Arrow, Care Plans
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { viewModel.navigateTo(MockupScreen.PROFILE_SETTINGS) },
          modifier = Modifier.testTag("subscription_back_btn")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = TextDark
          )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
          text = "Family Care Plans",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark,
          modifier = Modifier.testTag("subscription_title")
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.size(48.dp))
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "Free for Families in v1.0",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "All care coordination features are included at no cost",
        fontSize = 14.sp,
        color = TextMuted,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(28.dp))

      // 3 Plans in Horizontal Scroll
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        plans.forEachIndexed { idx, plan ->
          val isCurrent = selectedPlan == plan.name
          val emoji = when (idx) {
            0 -> "📦"
            1 -> "👑"
            else -> "⭐"
          }
          PlanCard(
            name = plan.name,
            price = plan.price,
            billingPeriod = plan.billingPeriod,
            features = plan.features,
            isCurrent = isCurrent,
            buttonText = if (isCurrent) "Active Mode" else plan.buttonText,
            iconEmoji = emoji,
            isHighlighted = plan.isHighlighted,
            onClick = {
              viewModel.selectPlan(plan.name)
              Toast.makeText(context, "${plan.name} mode selected", Toast.LENGTH_SHORT).show()
              viewModel.navigateTo(MockupScreen.SUCCESS_ALL_SET)
            }
          )
        }
      }
    }

    // Footer Security Notice
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 24.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = Icons.Default.Shield,
        contentDescription = null,
        tint = AppTeal,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "Your family data is private and encrypted",
        fontSize = 12.sp,
        color = TextMuted,
        fontWeight = FontWeight.Medium
      )
    }
  }
}

@Composable
private fun PlanCard(
  name: String,
  price: String,
  billingPeriod: String,
  features: List<String>,
  isCurrent: Boolean,
  buttonText: String,
  iconEmoji: String,
  isHighlighted: Boolean,
  onClick: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color.White,
    border = androidx.compose.foundation.BorderStroke(
      if (isHighlighted || isCurrent) 1.8.dp else 1.dp,
      if (isHighlighted || isCurrent) AppTeal else AppBorder
    ),
    modifier = Modifier
      .width(190.dp)
      .testTag("plan_card_${name.lowercase().replace(" ", "_")}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(if (isHighlighted) Color(0xFFFEF3C7) else Color(0xFFF1F5F9)),
        contentAlignment = Alignment.Center
      ) {
        Text(iconEmoji, fontSize = 20.sp)
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = name,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark
      )

      Spacer(modifier = Modifier.height(4.dp))

      Row(verticalAlignment = Alignment.Bottom) {
        Text(
          text = price,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark
        )
        Text(
          text = " • $billingPeriod",
          fontSize = 11.sp,
          color = TextMuted
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        features.forEach { feat ->
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Check,
              contentDescription = null,
              tint = AppTeal,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = feat,
              fontSize = 12.sp,
              color = TextMuted
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isCurrent) AppTealContainer else (if (isHighlighted) AppTeal else Color(0xFFF1F5F9))
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(38.dp)
      ) {
        Text(
          text = buttonText,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (isCurrent) AppTeal else (if (isHighlighted) Color.White else TextDark)
        )
      }
    }
  }
}
