package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

private val LightColorScheme = lightColorScheme(
  primary = AppTeal,
  onPrimary = Color.White,
  primaryContainer = AppTealContainer,
  onPrimaryContainer = OnAppTealContainer,
  secondary = PurpleSparkle,
  onSecondary = Color.White,
  secondaryContainer = PurpleSparkleBg,
  onSecondaryContainer = PurpleSparkle,
  tertiary = OrangeBadgeText,
  onTertiary = Color.White,
  tertiaryContainer = OrangeBadgeBg,
  onTertiaryContainer = OrangeBadgeText,
  background = AppBg,
  surface = AppSurface,
  surfaceVariant = AppSurfaceVariant,
  onBackground = TextDark,
  onSurface = TextDark,
  onSurfaceVariant = TextMuted,
  outline = AppBorder,
  outlineVariant = AppBorderLight,
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = LightColorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
