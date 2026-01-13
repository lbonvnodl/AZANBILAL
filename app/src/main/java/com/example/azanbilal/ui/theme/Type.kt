package com.example.azanbilal.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.azanbilal.R

/**
 * تعريف عائلة خط جنات المحلي لضمان استخدامه في كامل التطبيق.
 */
val JannaFontFamily = FontFamily(
    Font(R.font.jannaltregular, FontWeight.Normal),
    Font(R.font.jannaltbold, FontWeight.Bold)
)

val AppTypography = Typography(
    // 1. أنماط العرض الكبيرة جداً
    displayLarge = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Bold, fontSize = 57.sp),
    displayMedium = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Bold, fontSize = 45.sp),
    displaySmall = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp),

    // 2. أنماط العناوين البارزة
    headlineLarge = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp),
    headlineMedium = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp),
    headlineSmall = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp),

    // 3. أنماط العناوين المتوسطة (تستخدم في القوائم)
    titleLarge = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    titleSmall = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp),

    // 4. أنماط النصوص الأساسية
    bodyLarge = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp),

    // 5. أنماط التسميات (تستخدم في شريط التنقل)
    labelLarge = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = JannaFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp)
)
