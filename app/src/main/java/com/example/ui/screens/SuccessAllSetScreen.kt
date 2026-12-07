package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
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
fun SuccessAllSetScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val familyName by viewModel.familyName.collectAsState()
  val displayFamily = familyName.ifBlank { "your family" }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White)
      .navigationBarsPadding()
      .padding(horizontal = 28.dp, vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Spacer(modifier = Modifier.height(40.dp))

    // Giant Checkmark with Confetti
    Column(
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier.size(160.dp),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .size(10.dp)
            .clip(CircleShape)
            .background(Color(0xFFF59E0B))
        )
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .size(8.dp)
            .clip(CircleShape)
            .background(Color(0xFFEF4444))
        )
        Box(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .size(9.dp)
            .clip(CircleShape)
            .background(Color(0xFF3B82F6))
        )
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .size(8.dp)
            .clip(CircleShape)
            .background(AppTeal)
        )
        Box(
          modifier = Modifier
            .align(Alignment.CenterStart)
            .size(6.dp)
            .clip(CircleShape)
            .background(Color(0xFF8B5CF6))
        )
        Box(
          modifier = Modifier
            .align(Alignment.CenterEnd)
            .size(7.dp)
            .clip(CircleShape)
            .background(Color(0xFF10B981))
        )

        Box(
          modifier = Modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(GreenCheck),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Success",
            tint = Color.White,
            modifier = Modifier.size(54.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      Text(
        text = "You're all set!",
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Care coordination for $displayFamily is now\nready in ParentCare Hub.",
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = TextMuted,
        textAlign = TextAlign.Center,
        lineHeight = 22.sp
      )
    }

    // Bottom Action Buttons
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth()
    ) {
      Button(
        onClick = { viewModel.navigateTo(MockupScreen.HOME) },
        colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("success_go_dashboard_btn")
      ) {
        Text(
          text = "Go to Dashboard",
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color.White
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .clickable {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(
                Intent.EXTRA_TEXT,
                "Join our family care circle on ParentCare Hub to coordinate tasks, appointments, and daily check-ins!"
              )
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share ParentCare Hub"))
          }
          .padding(8.dp)
          .testTag("success_share_btn")
      ) {
        Icon(
          imageVector = Icons.Default.Share,
          contentDescription = null,
          tint = AppTeal,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Share with Family",
          fontSize = 14.sp,
          fontWeight = FontWeight.Medium,
          color = AppTeal
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
