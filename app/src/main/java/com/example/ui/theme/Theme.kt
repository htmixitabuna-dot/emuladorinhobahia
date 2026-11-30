package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val StudioDarkColorScheme = darkColorScheme(
  primary = ElectricCyan,
  onPrimary = OnCyan,
  primaryContainer = DeepCyanContainer,
  onPrimaryContainer = ElectricCyan,
  secondary = PhosphorEmerald,
  onSecondary = OnCyan,
  secondaryContainer = DeepEmeraldContainer,
  onSecondaryContainer = PhosphorEmerald,
  tertiary = VioletVulkan,
  onTertiary = OnCyan,
  tertiaryContainer = DeepVioletContainer,
  onTertiaryContainer = VioletVulkan,
  background = ObsidianBg,
  onBackground = InkPrimary,
  surface = CarbonSurface,
  onSurface = InkPrimary,
  surfaceVariant = CarbonElevated,
  onSurfaceVariant = InkSecondary,
  surfaceContainerHigh = CarbonElevated,
  surfaceContainerHighest = CarbonHighest,
  outline = SubtleOutline,
  outlineVariant = CarbonHighest,
  error = CoralAlert,
  onError = InkPrimary,
  errorContainer = DeepCoralContainer,
  onErrorContainer = CoralAlert,
)

private val StudioShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LiteEmuTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = StudioDarkColorScheme,
    typography = AppTypography,
    shapes = StudioShapes,
    content = content,
  )
}
