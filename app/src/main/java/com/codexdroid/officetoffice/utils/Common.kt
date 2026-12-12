package com.codexdroid.officetoffice.utils

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.codexdroid.officetoffice.utils.AppConstants.getUbuntuFont
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun LargeText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 40.sp,
        fontFamily = getUbuntuFont(true),
        modifier = modifier
    )
}

fun calculateTotalHours(startTime: Long, endTime: Long): String {
    var durationMillis = endTime - startTime
    if (durationMillis < 0) durationMillis += TimeUnit.DAYS.toMillis(1)
    val hours = TimeUnit.MILLISECONDS.toHours(durationMillis)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMillis) % 60
    return String.format(Locale.getDefault(), "%d.%02dHr", hours, minutes)
}