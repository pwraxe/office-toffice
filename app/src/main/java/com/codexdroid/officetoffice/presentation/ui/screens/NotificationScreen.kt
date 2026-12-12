package com.codexdroid.officetoffice.presentation.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.DatePicker
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.codexdroid.officetoffice.R
import com.codexdroid.officetoffice.data.datastore.workers.NotificationWorker
import com.codexdroid.officetoffice.data.model.ReminderData
import com.codexdroid.officetoffice.presentation.viewmodels.TaskViewModel
import com.codexdroid.officetoffice.utils.AppConstants
import com.codexdroid.officetoffice.utils.MicIcon
import com.codexdroid.officetoffice.utils.OnClickEvents
import com.codexdroid.officetoffice.utils.rememberVoiceInputLauncher
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

private enum class DateChipOption { NONE, TODAY, TOMORROW, CUSTOM }
private enum class OffsetUnit { MINUTES, HOURS }

@Composable
fun NotificationScreen(
    navHostController: NavHostController? = null,
    taskViewModel: TaskViewModel? = null
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var dateOption by remember { mutableStateOf(DateChipOption.NONE) }
    var isPeriodic by remember { mutableStateOf(false) }

    var showCustomOffsetSlider by remember { mutableStateOf(false) }
    var offsetUnit by remember { mutableStateOf(OffsetUnit.MINUTES) }
    var sliderValue by remember { mutableIntStateOf(15) }

    val context = LocalContext.current
    val reminders by (taskViewModel?.reminders?.collectAsState()
        ?: remember { mutableStateOf(emptyList()) })
    val pendingPrefill by (taskViewModel?.pendingReminderPrefill?.collectAsState()
        ?: remember { mutableStateOf(null) })

    LaunchedEffect(Unit) {
        taskViewModel?.triggerDataEvent(
            OnClickEvents.EVENT_REMINDER_SCREEN_OPEN,
            "NotificationScreen"
        )
    }

    LaunchedEffect(pendingPrefill) {
        pendingPrefill?.let { (prefillTitle, prefillDesc) ->
            title = prefillTitle
            description = prefillDesc
            taskViewModel?.clearPendingReminderPrefill()
        }
    }

    val launchTitleVoice = rememberVoiceInputLauncher(prompt = "Speak reminder title") { spoken ->
        title = if (title.isBlank()) spoken else "${title.trim()} $spoken"
        taskViewModel?.triggerDataEvent(OnClickEvents.EVENT_VOICE_TO_TEXT_USED, "NotificationScreen/Title")
    }

    val launchDescVoice = rememberVoiceInputLauncher(prompt = "Speak reminder details") { spoken ->
        description = if (description.isBlank()) spoken else "${description.trim()} $spoken"
        taskViewModel?.triggerDataEvent(OnClickEvents.EVENT_VOICE_TO_TEXT_USED, "NotificationScreen/Description")
    }

    val applyCalendarTarget: (Calendar, DateChipOption) -> Unit = { cal, opt ->
        selectedDate = "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
        selectedTime = String.format(
            Locale.US,
            "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
        dateOption = opt
    }

    val applyOffsetFromNow: (Int, Int) -> Unit = { field, amount ->
        val cal = Calendar.getInstance().apply { add(field, amount) }
        val todayCal = Calendar.getInstance()
        val opt = if (
            cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
            cal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
        ) {
            DateChipOption.TODAY
        } else {
            DateChipOption.TOMORROW
        }
        applyCalendarTarget(cal, opt)
    }

    val timeDisplay = remember(selectedTime) {
        if (selectedTime.isEmpty()) {
            "Select Time"
        } else {
            val (hour, minute) = selectedTime.split(":").map { it.toInt() }
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            SimpleDateFormat("hh:mm a", Locale.US).format(cal.time)
        }
    }

    val openDatePicker = {
        val calendar = Calendar.getInstance()
        val dialog = DatePickerDialog(
            context,
            { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
                selectedDate = "$dayOfMonth/${month + 1}/$year"
                dateOption = DateChipOption.CUSTOM
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.minDate = calendar.timeInMillis
        dialog.show()
    }

    val openTimePicker = {
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                selectedTime = String.format(Locale.US, "%02d:%02d", hourOfDay, minute)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    val isFormReady = title.trim().isNotEmpty() &&
        description.trim().isNotEmpty() &&
        selectedDate.isNotEmpty() &&
        selectedTime.isNotEmpty()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navHostController?.popBackStack() },
                        modifier = Modifier.semantics { contentDescription = "Back" }
                    ) {
                        BackArrowIcon(
                            color = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_add_notification),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Reminders (${reminders.size})",
                        fontSize = 22.sp,
                        fontFamily = AppConstants.getUbuntuFont(true),
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick 1-Tap Presets
                Text(
                    text = "Quick Schedule",
                    fontSize = 13.sp,
                    fontFamily = AppConstants.getUbuntuFont(true),
                    color = Color.Black.copy(alpha = 0.72f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "+15m" to { applyOffsetFromNow(Calendar.MINUTE, 15) },
                        "+30m" to { applyOffsetFromNow(Calendar.MINUTE, 30) },
                        "+1 hr" to { applyOffsetFromNow(Calendar.HOUR_OF_DAY, 1) },
                        "+2 hr" to { applyOffsetFromNow(Calendar.HOUR_OF_DAY, 2) },
                        "+5 hr" to { applyOffsetFromNow(Calendar.HOUR_OF_DAY, 5) },
                        "+10 hr" to { applyOffsetFromNow(Calendar.HOUR_OF_DAY, 10) },
                        "Next Day" to { applyOffsetFromNow(Calendar.DAY_OF_YEAR, 1) }
                    ).forEach { (chipLabel, action) ->
                        AssistChip(
                            onClick = action,
                            label = {
                                Text(
                                    text = chipLabel,
                                    fontSize = 12.sp,
                                    fontFamily = AppConstants.getUbuntuFont(true)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = {
                        Text(
                            text = "Title",
                            fontFamily = AppConstants.getUbuntuFont(false)
                        )
                    },
                    trailingIcon = {
                        FilledTonalIconButton(
                            onClick = launchTitleVoice,
                            modifier = Modifier.size(36.dp)
                        ) {
                            MicIcon(
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = TextStyle(
                        fontFamily = AppConstants.getUbuntuFont(false),
                        fontSize = 15.sp
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Black.copy(alpha = 0.3f),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = {
                        Text(
                            text = "Description",
                            fontFamily = AppConstants.getUbuntuFont(false)
                        )
                    },
                    trailingIcon = {
                        FilledTonalIconButton(
                            onClick = launchDescVoice,
                            modifier = Modifier.size(36.dp)
                        ) {
                            MicIcon(
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    textStyle = TextStyle(
                        fontFamily = AppConstants.getUbuntuFont(false),
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Black.copy(alpha = 0.3f),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Fast Date Chips
                Text(
                    text = "Date",
                    fontSize = 13.sp,
                    fontFamily = AppConstants.getUbuntuFont(true),
                    color = Color.Black.copy(alpha = 0.72f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = dateOption == DateChipOption.TODAY,
                        onClick = {
                            val cal = Calendar.getInstance()
                            selectedDate = "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
                            dateOption = DateChipOption.TODAY
                        },
                        label = { Text("Today", fontFamily = AppConstants.getUbuntuFont(true), fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = dateOption == DateChipOption.TOMORROW,
                        onClick = {
                            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
                            selectedDate = "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
                            dateOption = DateChipOption.TOMORROW
                        },
                        label = { Text("Tomorrow", fontFamily = AppConstants.getUbuntuFont(true), fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = dateOption == DateChipOption.CUSTOM,
                        onClick = openDatePicker,
                        label = {
                            Text(
                                text = if (dateOption == DateChipOption.CUSTOM && selectedDate.isNotEmpty()) selectedDate else "Custom",
                                fontFamily = AppConstants.getUbuntuFont(true),
                                fontSize = 12.sp
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Fast Time Chips + Custom Slider Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Time",
                        fontSize = 13.sp,
                        fontFamily = AppConstants.getUbuntuFont(true),
                        color = Color.Black.copy(alpha = 0.72f)
                    )
                    TextButton(onClick = { showCustomOffsetSlider = !showCustomOffsetSlider }) {
                        Text(
                            text = if (showCustomOffsetSlider) "Hide Quick Slider" else "Quick 1–60m / 1–24h Slider",
                            fontSize = 12.sp,
                            fontFamily = AppConstants.getUbuntuFont(true)
                        )
                    }
                }

                AnimatedVisibility(visible = showCustomOffsetSlider) {
                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.14f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = offsetUnit == OffsetUnit.MINUTES,
                                        onClick = {
                                            offsetUnit = OffsetUnit.MINUTES
                                            sliderValue = sliderValue.coerceIn(1, 60)
                                        },
                                        label = { Text("1–60 Min", fontSize = 12.sp, fontFamily = AppConstants.getUbuntuFont(true)) }
                                    )
                                    FilterChip(
                                        selected = offsetUnit == OffsetUnit.HOURS,
                                        onClick = {
                                            offsetUnit = OffsetUnit.HOURS
                                            sliderValue = sliderValue.coerceIn(1, 24)
                                        },
                                        label = { Text("1–24 Hr", fontSize = 12.sp, fontFamily = AppConstants.getUbuntuFont(true)) }
                                    )
                                }

                                Text(
                                    text = "+$sliderValue ${if (offsetUnit == OffsetUnit.MINUTES) "min" else "hr"}",
                                    fontSize = 14.sp,
                                    fontFamily = AppConstants.getUbuntuFont(true),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Slider(
                                value = sliderValue.toFloat(),
                                onValueChange = { raw ->
                                    val max = if (offsetUnit == OffsetUnit.MINUTES) 60 else 24
                                    sliderValue = raw.roundToInt().coerceIn(1, max)
                                },
                                onValueChangeFinished = {
                                    val field = if (offsetUnit == OffsetUnit.MINUTES) Calendar.MINUTE else Calendar.HOUR_OF_DAY
                                    applyOffsetFromNow(field, sliderValue)
                                },
                                valueRange = 1f..(if (offsetUnit == OffsetUnit.MINUTES) 60f else 24f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PickerSelectionCard(
                        label = "Selected Date",
                        value = selectedDate.ifEmpty { "Select Date" },
                        isSelected = selectedDate.isNotEmpty(),
                        onClick = openDatePicker,
                        modifier = Modifier.weight(1f)
                    )

                    PickerSelectionCard(
                        label = "Selected Time",
                        value = timeDisplay,
                        isSelected = selectedTime.isNotEmpty(),
                        onClick = openTimePicker,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Repeat Mode Toggle (One-Time vs Daily Periodic)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Repeat:",
                        fontSize = 13.sp,
                        fontFamily = AppConstants.getUbuntuFont(true),
                        color = Color.Black.copy(alpha = 0.72f)
                    )
                    FilterChip(
                        selected = !isPeriodic,
                        onClick = { isPeriodic = false },
                        label = {
                            Text("Once", fontSize = 12.sp, fontFamily = AppConstants.getUbuntuFont(true))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    FilterChip(
                        selected = isPeriodic,
                        onClick = { isPeriodic = true },
                        label = {
                            Text("Daily (Same Time)", fontSize = 12.sp, fontFamily = AppConstants.getUbuntuFont(true))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val (day, month, year) = selectedDate.split("/").map { it.toInt() }
                        val (hour, minute) = selectedTime.split(":").map { it.toInt() }

                        val reminderCalendar = Calendar.getInstance().apply {
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, month - 1)
                            set(Calendar.DAY_OF_MONTH, day)
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }

                        var delay = reminderCalendar.timeInMillis - System.currentTimeMillis()
                        if (isPeriodic && delay <= 0) {
                            reminderCalendar.add(Calendar.DAY_OF_YEAR, 1)
                            delay = reminderCalendar.timeInMillis - System.currentTimeMillis()
                        }

                        if (delay > 0) {
                            val cleanTitle = title.trim()
                            val cleanDesc = description.trim()
                            val notificationId = System.currentTimeMillis().toInt()

                            val inputData = Data.Builder()
                                .putString("title", cleanTitle)
                                .putString("description", cleanDesc)
                                .putBoolean("is_periodic", isPeriodic)
                                .putInt("notification_id", notificationId)
                                .build()

                            val workRequest = if (isPeriodic) {
                                PeriodicWorkRequestBuilder<NotificationWorker>(1, TimeUnit.DAYS)
                                    .setInputData(inputData)
                                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                                    .build()
                            } else {
                                OneTimeWorkRequestBuilder<NotificationWorker>()
                                    .setInputData(inputData)
                                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                                    .build()
                            }

                            WorkManager.getInstance(context).enqueue(workRequest)

                            taskViewModel?.saveScheduledReminder(
                                ReminderData(
                                    workId = workRequest.id.toString(),
                                    title = cleanTitle,
                                    description = cleanDesc,
                                    scheduledAt = reminderCalendar.timeInMillis,
                                    isPeriodic = isPeriodic
                                )
                            )

                            taskViewModel?.triggerDataEvent(
                                if (isPeriodic) OnClickEvents.EVENT_REMINDER_PERIODIC_CREATED else OnClickEvents.EVENT_REMINDER_CREATED,
                                "NotificationScreen"
                            )

                            Toast.makeText(
                                context,
                                if (isPeriodic) "Daily reminder set" else "Reminder set successfully",
                                Toast.LENGTH_SHORT
                            ).show()

                            // Reset inputs so user can immediately schedule another reminder
                            title = ""
                            description = ""
                            selectedDate = ""
                            selectedTime = ""
                            dateOption = DateChipOption.NONE
                        } else {
                            Toast.makeText(
                                context,
                                "Please select a future time",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = isFormReady
                ) {
                    Text(
                        text = if (isPeriodic) "Schedule Daily Reminder" else "Remind me",
                        fontFamily = AppConstants.getUbuntuFont(true),
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Scheduled Reminders List
                Text(
                    text = "Scheduled Notifications (${reminders.size})",
                    fontSize = 16.sp,
                    fontFamily = AppConstants.getUbuntuFont(true),
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (reminders.isEmpty()) {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.14f))
                    ) {
                        Text(
                            text = "No scheduled reminders yet. Pick a quick chip or custom time above.",
                            fontSize = 13.sp,
                            fontFamily = AppConstants.getUbuntuFont(false),
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        reminders.forEach { reminder ->
                            ScheduledReminderCard(
                                reminder = reminder,
                                onCancel = {
                                    runCatching {
                                        WorkManager.getInstance(context)
                                            .cancelWorkById(UUID.fromString(reminder.workId))
                                    }
                                    taskViewModel?.deleteScheduledReminder(reminder.id)
                                    taskViewModel?.triggerDataEvent(
                                        OnClickEvents.EVENT_REMINDER_CANCELLED,
                                        "NotificationScreen"
                                    )
                                    Toast.makeText(context, "Reminder cancelled", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ScheduledReminderCard(
    reminder: ReminderData,
    onCancel: () -> Unit
) {
    val timeLabel = remember(reminder.scheduledAt, reminder.isPeriodic) {
        if (reminder.isPeriodic) {
            val dailyTime = SimpleDateFormat("hh:mm a", Locale.US).format(reminder.scheduledAt)
            "Daily at $dailyTime"
        } else {
            AppConstants.formatTime(reminder.scheduledAt)
        }
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.2f)),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.title,
                    fontSize = 15.sp,
                    fontFamily = AppConstants.getUbuntuFont(true),
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = reminder.description,
                    fontSize = 13.sp,
                    fontFamily = AppConstants.getUbuntuFont(false),
                    color = Color.Black.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = timeLabel,
                    fontSize = 12.sp,
                    fontFamily = AppConstants.getUbuntuFont(true),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            TextButton(onClick = onCancel) {
                Text(
                    text = "Cancel",
                    color = Color(0xFFFF0000),
                    fontFamily = AppConstants.getUbuntuFont(true),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun BackArrowIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val cy = size.height / 2f
        val left = size.width * 0.15f
        val right = size.width * 0.85f
        val head = size.height * 0.28f

        drawLine(
            color = color,
            start = Offset(right, cy),
            end = Offset(left, cy),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(left, cy),
            end = Offset(left + head, cy - head),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(left, cy),
            end = Offset(left + head, cy + head),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PickerSelectionCard(
    label: String,
    value: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "pickerScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            Color.Black.copy(alpha = 0.3f)
        },
        animationSpec = tween(200),
        label = "pickerBorder"
    )

    OutlinedCard(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
            } else {
                Color.White
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontFamily = AppConstants.getUbuntuFont(false),
                color = Color.Black.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                fontFamily = AppConstants.getUbuntuFont(true),
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationScreenPreview() {
    NotificationScreen()
}