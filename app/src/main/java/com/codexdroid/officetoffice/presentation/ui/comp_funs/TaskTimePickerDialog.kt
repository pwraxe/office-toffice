package com.codexdroid.officetoffice.presentation.ui.comp_funs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.codexdroid.officetoffice.utils.AppConstants.getUbuntuFont
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskTimePickerDialog(
    timeFor: String,
    initialTimestamp: Long = 0L,
    onDismissRequest: () -> Unit,
    onTimeSelected: (Long) -> Unit
) {
    val initialCal = remember(timeFor, initialTimestamp) {
        Calendar.getInstance().apply {
            if (initialTimestamp > 0L) {
                timeInMillis = initialTimestamp
            } else {
                val currentHour = get(Calendar.HOUR_OF_DAY)
                if (timeFor == "AM") {
                    if (currentHour >= 12) set(Calendar.HOUR_OF_DAY, 9)
                } else {
                    if (currentHour < 12) set(Calendar.HOUR_OF_DAY, 18)
                }
            }
        }
    }

    val timePicker = rememberTimePickerState(
        initialHour = initialCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = initialCal.get(Calendar.MINUTE),
        is24Hour = false
    )

    val baseTypography = MaterialTheme.typography
    val ubuntuFont = getUbuntuFont(true)
    val pickerTypography = remember(baseTypography, ubuntuFont) {
        baseTypography.copy(
            displayLarge = baseTypography.displayLarge.copy(fontFamily = ubuntuFont),
            displayMedium = baseTypography.displayMedium.copy(fontFamily = ubuntuFont),
            displaySmall = baseTypography.displaySmall.copy(fontFamily = ubuntuFont),
            headlineLarge = baseTypography.headlineLarge.copy(fontFamily = ubuntuFont),
            headlineMedium = baseTypography.headlineMedium.copy(fontFamily = ubuntuFont),
            bodyLarge = baseTypography.bodyLarge.copy(fontFamily = getUbuntuFont(false)),
            bodyMedium = baseTypography.bodyMedium.copy(fontFamily = getUbuntuFont(false)),
            labelLarge = baseTypography.labelLarge.copy(fontFamily = ubuntuFont),
            labelMedium = baseTypography.labelMedium.copy(fontFamily = ubuntuFont)
        )
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 400.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (timeFor == "AM") "Select Check-In Time" else "Select Check-Out Time",
                    fontSize = 18.sp,
                    fontFamily = getUbuntuFont(true),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                MaterialTheme(
                    colorScheme = MaterialTheme.colorScheme,
                    typography = pickerTypography
                ) {
                    CompositionLocalProvider(
                        LocalTextStyle provides TextStyle(fontFamily = ubuntuFont)
                    ) {
                        TimePicker(
                            state = timePicker,
                            layoutType = TimePickerLayoutType.Vertical
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text(
                            text = "Cancel",
                            fontFamily = getUbuntuFont(false)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val resultCalendar = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, timePicker.hour)
                                set(Calendar.MINUTE, timePicker.minute)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            onTimeSelected(resultCalendar.timeInMillis)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "SELECT",
                            fontFamily = getUbuntuFont(true)
                        )
                    }
                }
            }
        }
    }
}
