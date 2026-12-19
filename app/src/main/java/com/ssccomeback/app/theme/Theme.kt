package com.ssccomeback.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Refined Nothing OS Design System:
 * - Calm pure OLED canvas (#000000) with matte elevated surfaces (#111111 / #181818).
 * - Clean Sans-Serif for crisp Bangla + English readability.
 * - Monospace reserved strictly for numbers, clocks, timers & index badges.
 * - Signature Signal Red (#D71921) used sparingly as focal pulse / alert accent.
 */
object AppColors {
    val Bg = Color(0xFF000000)
    val NavBar = Color(0xFF0A0A0A)
    val Card = Color(0xFF111111)
    val CardElevated = Color(0xFF191919)
    val Hairline = Color(0xFF262626)
    val HairlineStrong = Color(0xFF3A3A3A)

    val White = Color(0xFFFFFFFF)
    val Red = Color(0xFFD71921)
    val RedSoft = Color(0x24D71921)
    val Success = Color(0xFFE5E5E5)       // Calm crisp white/silver completion
    val CheckGreen = Color(0xFF22C55E)    // Minimal completed dot only

    val TextPrimary = Color(0xFFF5F5F5)
    val TextSecondary = Color(0xFFB5B5B5)
    val TextMuted = Color(0xFF7A7A7A)
}

object AppType {
    // Precision numeric / clock face
    val Mono = FontFamily.Monospace
    // Clean readable UI face for Bangla + English
    val Sans = FontFamily.Default
}

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = AppType.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = AppColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = AppType.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = AppColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = AppType.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        color = AppColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = AppType.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        color = AppColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = AppType.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = AppColors.TextMuted
    )
)

private val NothingColorScheme = darkColorScheme(
    primary = AppColors.White,
    onPrimary = Color.Black,
    secondary = AppColors.Red,
    onSecondary = Color.White,
    background = AppColors.Bg,
    surface = AppColors.Card,
    surfaceVariant = AppColors.CardElevated,
    onBackground = AppColors.TextPrimary,
    onSurface = AppColors.TextPrimary,
    onSurfaceVariant = AppColors.TextSecondary,
    outline = AppColors.Hairline,
    error = AppColors.Red
)

@Composable
fun SSCComebackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NothingColorScheme,
        typography = AppTypography,
        content = content
    )
}
