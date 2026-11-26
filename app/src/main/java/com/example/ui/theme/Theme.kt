package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ConnectRepLightColorScheme = lightColorScheme(
  primary = BrandBlue,
  onPrimary = Color.White,
  primaryContainer = BrandBlueContainer,
  onPrimaryContainer = BrandBlueOnContainer,
  secondary = ConversionEmerald,
  onSecondary = Color.White,
  secondaryContainer = ConversionEmeraldContainer,
  onSecondaryContainer = ConversionEmeraldOnContainer,
  tertiary = BrandBlueDark,
  onTertiary = Color.White,
  background = SurfaceSlate,
  onBackground = InkPrimary,
  surface = SurfaceWhite,
  onSurface = InkPrimary,
  surfaceVariant = SurfaceMuted,
  onSurfaceVariant = InkSecondary,
  outline = BorderSlate,
  outlineVariant = BorderSlate,
  error = ErrorRed,
  onError = Color.White,
)

private val ConnectRepDarkColorScheme = darkColorScheme(
  primary = BrandBlue,
  onPrimary = Color.White,
  primaryContainer = BrandBlueOnContainer,
  onPrimaryContainer = BrandBlueContainer,
  secondary = ConversionEmerald,
  onSecondary = Color.White,
  secondaryContainer = ConversionEmeraldOnContainer,
  onSecondaryContainer = ConversionEmeraldContainer,
  background = DarkBackground,
  onBackground = DarkInk,
  surface = DarkSurface,
  onSurface = DarkInk,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkInkSecondary,
  outline = DarkBorder,
  outlineVariant = DarkBorder,
  error = ErrorRed,
  onError = Color.White,
)

val ConnectRepShapes = Shapes(
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(12.dp),
  large = RoundedCornerShape(16.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun ConnectRepTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) ConnectRepDarkColorScheme else ConnectRepLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = ConnectRepTypography,
    shapes = ConnectRepShapes,
    content = content,
  )
}
