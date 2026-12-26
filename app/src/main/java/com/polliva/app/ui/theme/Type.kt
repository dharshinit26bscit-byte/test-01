package com.polliva.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PollivaTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

fun scaledPollivaTypography(scale: Float): Typography = Typography(
    displaySmall = PollivaTypography.displaySmall.copy(fontSize = (30 * scale).sp, lineHeight = (36 * scale).sp),
    headlineMedium = PollivaTypography.headlineMedium.copy(fontSize = (24 * scale).sp, lineHeight = (30 * scale).sp),
    titleLarge = PollivaTypography.titleLarge.copy(fontSize = (19 * scale).sp, lineHeight = (25 * scale).sp),
    titleMedium = PollivaTypography.titleMedium.copy(fontSize = (16 * scale).sp, lineHeight = (22 * scale).sp),
    bodyLarge = PollivaTypography.bodyLarge.copy(fontSize = (15 * scale).sp, lineHeight = (22 * scale).sp),
    bodyMedium = PollivaTypography.bodyMedium.copy(fontSize = (14 * scale).sp, lineHeight = (20 * scale).sp),
    labelLarge = PollivaTypography.labelLarge.copy(fontSize = (13 * scale).sp, lineHeight = (18 * scale).sp),
    labelSmall = PollivaTypography.labelSmall.copy(fontSize = (11 * scale).sp, lineHeight = (14 * scale).sp)
)
