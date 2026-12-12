package com.codexdroid.officetoffice.utils

import java.util.Locale
import java.util.concurrent.TimeUnit

fun calculateTotalHours(startTime: Long, endTime: Long): String {
    var durationMillis = endTime - startTime
    if (durationMillis < 0) durationMillis += TimeUnit.DAYS.toMillis(1)
    val hours = TimeUnit.MILLISECONDS.toHours(durationMillis)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMillis) % 60
    return String.format(Locale.getDefault(), "%d.%02dHr", hours, minutes)
}
