package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.GoogleAuthHelper
import com.example.model.MockupScreen
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun WelcomeScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  var isSigningIn by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White)
      .navigationBarsPadding()
      .padding(horizontal = 28.dp, vertical = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Spacer(modifier = Modifier.height(16.dp))

    // Top Brand Section
    Column(
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(68.dp)
          .clip(CircleShape)
          .background(AppTealContainer)
          .border(2.dp, AppTeal, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(Color.White),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = AppTeal,
            modifier = Modifier.size(24.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "ParentCare Hub",
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        letterSpacing = (-0.5).sp
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "Family care. Simplified.",
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = TextMuted
      )
    }

    // Family Illustration with Warm Heart
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 8.dp)
    ) {
      Box(
        modifier = Modifier
          .size(32.dp)
          .clip(CircleShape)
          .background(Color(0xFFFFF0D9)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Favorite,
          contentDescription = null,
          tint = Color(0xFFF59E0B),
          modifier = Modifier.size(16.dp)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Image(
        painter = painterResource(id = R.drawable.parentcare_family_group_1794300214538),
        contentDescription = "Family members illustration",
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp)
          .clip(RoundedCornerShape(20.dp)),
        contentScale = ContentScale.Fit
      )

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "Stay connected. Stay informed.\nTake care, together.",
        fontSize = 14.sp,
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
        onClick = { viewModel.navigateTo(MockupScreen.ONBOARDING_1) },
        colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("welcome_get_started_btn")
      ) {
        Text(
          text = "Get Started",
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color.White
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedButton(
        onClick = {
          isSigningIn = true
          GoogleAuthHelper.onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
              isSigningIn = false
              Toast.makeText(context, "Signed in with Google!", Toast.LENGTH_SHORT).show()
              viewModel.navigateTo(MockupScreen.HOME)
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
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = Color(0xFFF8FAFC),
          contentColor = TextDark
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("welcome_google_sign_in_btn")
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
            Text(
              text = "Sign in with Google",
              fontSize = 15.sp,
              fontWeight = FontWeight.SemiBold,
              color = TextDark
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Continue to Dashboard",
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          color = AppTeal,
          modifier = Modifier
            .clickable { viewModel.navigateTo(MockupScreen.HOME) }
            .padding(8.dp)
            .testTag("welcome_login_link")
        )

        Text(
          text = "•",
          fontSize = 13.sp,
          color = TextLight
        )

        Text(
          text = "Privacy Policy",
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          color = TextMuted,
          modifier = Modifier
            .clickable { viewModel.openPrivacyPolicy(MockupScreen.WELCOME) }
            .padding(8.dp)
            .testTag("welcome_privacy_link")
        )
      }
    }
  }
}
