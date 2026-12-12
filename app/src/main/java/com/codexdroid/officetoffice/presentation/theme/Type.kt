package com.codexdroid.officetoffice.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.codexdroid.officetoffice.utils.AppConstants

val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = AppConstants.getUbuntuFont(false),
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)
