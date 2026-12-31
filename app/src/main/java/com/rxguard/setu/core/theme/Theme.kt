package com.rxguard.setu.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val RxNavy = Color(0xFF0B2A5B)
val RxTeal = Color(0xFF0D6E64)
val RxTealDeep = Color(0xFF063E39)
val RxPage = Color(0xFFF4F7FB)
val RxInk = Color(0xFF1B2430)
val RxMuted = Color(0xFF3E4A5C)
val RxLine = Color(0xFFD5DDE8)
val RxMatchBg = Color(0xFFFDECEC)
val RxMatchFg = Color(0xFF8C1D18)
val RxNearBg = Color(0xFFFFF6DE)
val RxNearFg = Color(0xFF6B3E00)
val RxNeutralBg = Color(0xFFEEF2F6)

private val RxColors = lightColorScheme(
  primary = RxNavy,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFD6E2F5),
  onPrimaryContainer = RxNavy,
  secondary = RxTeal,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFCCEBE7),
  onSecondaryContainer = RxTealDeep,
  tertiary = RxNearFg,
  onTertiary = Color.White,
  background = RxPage,
  onBackground = RxInk,
  surface = Color.White,
  onSurface = RxInk,
  surfaceVariant = Color(0xFFE7EDF5),
  onSurfaceVariant = RxMuted,
  error = RxMatchFg,
  onError = Color.White,
  errorContainer = RxMatchBg,
  onErrorContainer = RxMatchFg,
  outline = RxLine,
)

private val RxType = Typography(
  headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.3).sp),
  headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
  titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
  titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
  bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
  bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
  bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
  labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
  labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
)

private val RxShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RxTheme(content: @Composable () -> Unit) {
  MaterialTheme(colorScheme = RxColors, typography = RxType, shapes = RxShapes, content = content)
}
