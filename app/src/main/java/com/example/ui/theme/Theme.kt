package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val AppColorScheme =
  darkColorScheme(
    primary = RedPrimary,
    secondary = RedLight,
    tertiary = RedDark,
    background = BlackBackground,
    surface = BlackSurface,
    onPrimary = WhitePure,
    onSecondary = WhitePure,
    onTertiary = WhitePure,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = TextSecondary
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme for red/black aesthetic
  dynamicColor: Boolean = false, // Disable dynamic colors to keep red/black
  content: @Composable () -> Unit,
) {
  val colorScheme = AppColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
