package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class EthioPayExtendedColors(
  val headerGradientStart: Color,
  val headerGradientEnd: Color,
  val brandGreen: Color,
  val onBrandGreen: Color,
  val creditText: Color,
  val creditContainer: Color,
  val debitText: Color,
  val debitContainer: Color,
)

private val LightExtendedColors =
  EthioPayExtendedColors(
    headerGradientStart = EthioBluePrimary,
    headerGradientEnd = EthioBlueDeep,
    brandGreen = EthioGreenSecondary,
    onBrandGreen = Color.White,
    creditText = CreditGreen,
    creditContainer = CreditGreenBg,
    debitText = DebitRed,
    debitContainer = DebitRedBg,
  )

private val DarkExtendedColors =
  EthioPayExtendedColors(
    headerGradientStart = Color(0xFF005AA3),
    headerGradientEnd = Color(0xFF00325E),
    brandGreen = EthioGreenSecondary,
    onBrandGreen = Color(0xFF122300),
    creditText = Color(0xFF4ADE80),
    creditContainer = Color(0xFF143A24),
    debitText = Color(0xFFF87171),
    debitContainer = Color(0xFF3E1818),
  )

val LocalEthioPayColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme =
  lightColorScheme(
    primary = EthioBluePrimary,
    onPrimary = Color.White,
    primaryContainer = EthioBlueLightContainer,
    onPrimaryContainer = EthioBlueOnContainer,
    secondary = EthioGreenDeep,
    onSecondary = Color.White,
    secondaryContainer = EthioGreenContainer,
    onSecondaryContainer = EthioGreenOnContainer,
    background = EthioBgLight,
    onBackground = EthioTextDark,
    surface = EthioSurfaceLight,
    onSurface = EthioTextDark,
    surfaceVariant = EthioSurfaceVariantLight,
    onSurfaceVariant = EthioTextMuted,
    outline = EthioOutlineLight,
    error = DebitRed,
    onError = Color.White,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = EthioBlueDarkPrimary,
    onPrimary = EthioBlueDarkOnPrimary,
    primaryContainer = EthioBlueDarkContainer,
    onPrimaryContainer = EthioBlueDarkOnContainer,
    secondary = EthioGreenDarkSecondary,
    onSecondary = EthioGreenDarkOnSecondary,
    secondaryContainer = EthioGreenDarkContainer,
    onSecondaryContainer = EthioGreenContainer,
    background = EthioBgDark,
    onBackground = EthioTextLight,
    surface = EthioSurfaceDark,
    onSurface = EthioTextLight,
    surfaceVariant = EthioSurfaceVariantDark,
    onSurfaceVariant = EthioTextMutedDark,
    outline = EthioOutlineDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
  )

val EthioPayShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun EthioPayTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

  CompositionLocalProvider(LocalEthioPayColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = EthioPayTypography,
      shapes = EthioPayShapes,
      content = content,
    )
  }
}
