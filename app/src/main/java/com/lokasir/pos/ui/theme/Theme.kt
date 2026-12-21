package com.lokasir.pos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val SkyBackground = Color(0xFFF0F9FF)
val SkySurface = Color(0xFFFFFFFF)
val SkyContainer = Color(0xFFE0F2FE)
val SkyContainerStrong = Color(0xFFBAE6FD)
val SkyPrimary = Color(0xFF0284C7)
val SkyPrimaryDark = Color(0xFF0369A1)
val SkySecondary = Color(0xFF38BDF8)
val SkyNavy = Color(0xFF0C4A6E)
val SkyMutedText = Color(0xFF475569)
val SkyOutline = Color(0xFFCBD5E1)

val SuccessGreen = Color(0xFF059669)
val SuccessGreenBg = Color(0xFFD1FAE5)
val WarningAmber = Color(0xFFD97706)
val WarningAmberBg = Color(0xFFFEF3C7)
val DangerRed = Color(0xFFDC2626)
val DangerRedBg = Color(0xFFFEE2E2)

private val LokasirLightColorScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = Color.White,
    primaryContainer = SkyContainerStrong,
    onPrimaryContainer = SkyNavy,
    secondary = SkySecondary,
    onSecondary = SkyNavy,
    secondaryContainer = SkyContainer,
    onSecondaryContainer = SkyNavy,
    tertiary = SkyPrimaryDark,
    onTertiary = Color.White,
    background = SkyBackground,
    onBackground = SkyNavy,
    surface = SkySurface,
    onSurface = SkyNavy,
    surfaceVariant = SkyContainer,
    onSurfaceVariant = SkyMutedText,
    outline = SkyOutline,
    error = DangerRed,
    onError = Color.White
)

private val LokasirTypography = Typography(
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SkyNavy),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SkyNavy),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = SkyNavy),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, color = SkyNavy),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = SkyMutedText),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun LokasirTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LokasirLightColorScheme,
        typography = LokasirTypography,
        content = content
    )
}
