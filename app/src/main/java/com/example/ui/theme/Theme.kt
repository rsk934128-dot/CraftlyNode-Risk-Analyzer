package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StatusPalette(
  val safe: Color,
  val safeContainer: Color,
  val warning: Color,
  val warningContainer: Color,
  val critical: Color,
  val criticalContainer: Color,
  val cardBorder: Color,
  val telemetrySurface: Color,
)

private val DarkStatusPalette =
  StatusPalette(
    safe = EmeraldSafe,
    safeContainer = EmeraldContainerDark,
    warning = AmberWarning,
    warningContainer = AmberContainerDark,
    critical = RoseCritical,
    criticalContainer = RoseContainerDark,
    cardBorder = SlateBorder,
    telemetrySurface = Color(0xFF0D1526),
  )

private val LightStatusPalette =
  StatusPalette(
    safe = Color(0xFF047857),
    safeContainer = EmeraldContainerLight,
    warning = Color(0xFFB45309),
    warningContainer = AmberContainerLight,
    critical = Color(0xFFBE123C),
    criticalContainer = RoseContainerLight,
    cardBorder = LightBorder,
    telemetrySurface = Color(0xFFE2E8F0),
  )

val LocalStatusPalette = staticCompositionLocalOf { DarkStatusPalette }

private val NodeAuditDarkColorScheme =
  darkColorScheme(
    primary = CyanPulse,
    onPrimary = Color(0xFF05202B),
    primaryContainer = CyanMuted,
    onPrimaryContainer = Color(0xFFA5F3FC),
    secondary = AmberWarning,
    onSecondary = Color(0xFF2B1B00),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = EmeraldSafe,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = RoseCritical,
    onError = Color(0xFF3A0614),
    errorContainer = RoseContainerDark,
    onErrorContainer = Color(0xFFFECDD3),
    background = DeepNavy,
    onBackground = SlateTextPrimary,
    surface = SlateSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = SlateTextSecondary,
    outline = SlateBorder,
    outlineVariant = Color(0xFF1E2B44),
  )

private val NodeAuditLightColorScheme =
  lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = Color(0xFF083344),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = Color(0xFF064E3B),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = RoseContainerLight,
    onErrorContainer = Color(0xFF881337),
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = Color(0xFFE2E8F0),
  )

val NodeAuditShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun NodeAuditTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) NodeAuditDarkColorScheme else NodeAuditLightColorScheme
  val statusPalette = if (darkTheme) DarkStatusPalette else LightStatusPalette

  CompositionLocalProvider(LocalStatusPalette provides statusPalette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = NodeAuditShapes,
      content = content,
    )
  }
}

object NodeAuditThemeDefaults {
  val statusPalette: StatusPalette
    @Composable get() = LocalStatusPalette.current
}
