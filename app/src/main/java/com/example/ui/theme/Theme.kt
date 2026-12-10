package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = CobaltPrimary,
  onPrimary = OnCobalt,
  primaryContainer = CobaltContainer,
  onPrimaryContainer = OnCobaltContainer,
  secondary = TerracottaSecondary,
  onSecondary = OnTerracotta,
  secondaryContainer = TerracottaContainer,
  onSecondaryContainer = OnTerracottaContainer,
  tertiary = SageTertiary,
  onTertiary = OnSage,
  tertiaryContainer = SageContainer,
  onTertiaryContainer = OnSageContainer,
  background = AlabasterBackground,
  onBackground = InkNavy,
  surface = CreamSurface,
  onSurface = InkNavy,
  surfaceVariant = WarmSandSurfaceVariant,
  onSurfaceVariant = SlateMuted,
  surfaceContainerLow = WarmSurfaceContainer,
  surfaceContainer = WarmSurfaceContainer,
  surfaceContainerHigh = WarmSurfaceContainerHigh,
  outline = WarmOutline,
  outlineVariant = WarmOutline,
  error = ErrorCrimson,
  errorContainer = ErrorContainerLight,
  onErrorContainer = OnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkCobaltPrimary,
  onPrimary = DarkOnCobalt,
  primaryContainer = DarkCobaltContainer,
  onPrimaryContainer = DarkOnCobaltContainer,
  secondary = DarkTerracotta,
  onSecondary = DarkOnTerracotta,
  secondaryContainer = DarkTerracottaContainer,
  onSecondaryContainer = DarkOnTerracottaContainer,
  tertiary = DarkSage,
  onTertiary = DarkOnSage,
  tertiaryContainer = DarkSageContainer,
  onTertiaryContainer = DarkOnSageContainer,
  background = MidnightBackground,
  onBackground = MoonlightText,
  surface = MidnightSurface,
  onSurface = MoonlightText,
  surfaceVariant = MidnightSurfaceVariant,
  onSurfaceVariant = MidnightMuted,
  surfaceContainerLow = MidnightContainer,
  surfaceContainer = MidnightContainer,
  surfaceContainerHigh = MidnightContainerHigh,
  outline = MidnightOutline,
  outlineVariant = MidnightOutline,
)

val ConjuguerShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ConjuguerTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = ConjuguerTypography,
    shapes = ConjuguerShapes,
    content = content,
  )
}
