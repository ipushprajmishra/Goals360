package com.kalend.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object KalendColors {
    val PaperBackground = Color(0xFFFAF6EE)
    val PaperSurface = Color(0xFFF3EDE1)
    val PaperCard = Color(0xFFFFFDF9)
    val PaperBorder = Color(0xFFDFD6C7)
    val RuledLine = Color(0xFFE8E0D2)

    val InkPrimary = Color(0xFF1E242B)
    val InkSecondary = Color(0xFF5D656E)
    val InkMuted = Color(0xFF8C939B)

    val Terracotta = Color(0xFFC85A32)
    val TerracottaSoft = Color(0xFFF6E3DC)

    val SageGreen = Color(0xFF2E6F5E)
    val SageSoft = Color(0xFFDCECE7)

    val WaterBlue = Color(0xFF2B6CB0)
    val WaterSoft = Color(0xFFDFECF8)

    val AmberGold = Color(0xFFB7791F)
    val AmberSoft = Color(0xFFFAF0DC)
}

private val KalendColorScheme = lightColorScheme(
    primary = KalendColors.Terracotta,
    onPrimary = Color.White,
    primaryContainer = KalendColors.TerracottaSoft,
    onPrimaryContainer = KalendColors.InkPrimary,
    secondary = KalendColors.SageGreen,
    onSecondary = Color.White,
    secondaryContainer = KalendColors.SageSoft,
    onSecondaryContainer = KalendColors.InkPrimary,
    tertiary = KalendColors.WaterBlue,
    onTertiary = Color.White,
    background = KalendColors.PaperBackground,
    onBackground = KalendColors.InkPrimary,
    surface = KalendColors.PaperCard,
    onSurface = KalendColors.InkPrimary,
    surfaceVariant = KalendColors.PaperSurface,
    onSurfaceVariant = KalendColors.InkSecondary,
    outline = KalendColors.PaperBorder
)

val KalendTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        color = KalendColors.InkPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = KalendColors.InkPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = KalendColors.InkPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = KalendColors.InkPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = KalendColors.InkSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = KalendColors.InkSecondary
    )
)

@Composable
fun KalendTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KalendColorScheme,
        typography = KalendTypography,
        content = content
    )
}
