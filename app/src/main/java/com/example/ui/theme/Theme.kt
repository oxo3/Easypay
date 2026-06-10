package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

// Light Scheme for Vibrant Palette
private val LightColorScheme =
  lightColorScheme(
    primary = PrimaryBlue,
    secondary = DarkBlue,
    tertiary = LightBlue,
    background = AppBackground,
    surface = AppSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = CustomSlate950,
    onSurface = CustomSlate950
  )

// Dark Scheme for consistent brand recognition, maintaining premium contrast
private val DarkColorScheme =
  darkColorScheme(
    primary = PrimaryBlue,
    secondary = DarkBlue,
    tertiary = LightBlue,
    background = AppBackground, // Keep main light background as requested by Vibrant theme
    surface = AppSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = CustomSlate950,
    onSurface = CustomSlate950
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color by default to guarantee our custom Vibrant brand identity
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
