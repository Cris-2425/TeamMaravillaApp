package com.example.teammaravillaapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.unit.sp
import com.example.teammaravillaapp.R

private val appFontFamily = FontFamily(Font(R.font.inter))

private val baseline = Typography()

val AppTypography = Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = appFontFamily),
    displayMedium = baseline.displayMedium.copy(fontFamily = appFontFamily),
    displaySmall = baseline.displaySmall.copy(fontFamily = appFontFamily),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = appFontFamily, fontSize = 28.sp, lineHeight = 34.sp),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = appFontFamily, fontSize = 26.sp, lineHeight = 32.sp),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = appFontFamily, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = baseline.titleLarge.copy(fontFamily = appFontFamily, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = baseline.titleMedium.copy(fontFamily = appFontFamily, fontSize = 18.sp, lineHeight = 24.sp),
    titleSmall = baseline.titleSmall.copy(fontFamily = appFontFamily),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = appFontFamily),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = appFontFamily),
    bodySmall = baseline.bodySmall.copy(fontFamily = appFontFamily),
    labelLarge = baseline.labelLarge.copy(fontFamily = appFontFamily),
    labelMedium = baseline.labelMedium.copy(fontFamily = appFontFamily),
    labelSmall = baseline.labelSmall.copy(fontFamily = appFontFamily),
)
