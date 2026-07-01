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

private val DarkColorScheme =
  darkColorScheme(
    primary = PurplePrimary,
    onPrimary = PurpleOnPrimary,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = PurpleOnContainer,
    secondary = PurpleSecondary,
    onSecondary = PurpleOnSecondary,
    tertiary = OrangeTertiary,
    onTertiary = OrangeOnTertiary,
    tertiaryContainer = OrangeContainer,
    background = PitchBlack,
    onBackground = TextWhite,
    surface = SurfaceDarkCharcoal,
    onSurface = TextWhite,
    surfaceVariant = CardDarkCharcoal,
    onSurfaceVariant = TextGray,
    outline = SurfaceBorder,
    error = ErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark mode by default
  dynamicColor: Boolean = false, // Disable dynamic colors to preserve exact high-security brand colors
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme // Always use our custom Aura Secure palette

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
