package com.codexdroid.officetoffice.presentation.ui.screens

import android.os.VibrationEffect
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.codexdroid.officetoffice.R
import com.codexdroid.officetoffice.data.model.TaskData
import com.codexdroid.officetoffice.presentation.ui.comp_funs.MenuBottomSheet
import com.codexdroid.officetoffice.presentation.ui.comp_funs.NewTaskDialog
import com.codexdroid.officetoffice.presentation.ui.comp_funs.OnBoardingDialog
import com.codexdroid.officetoffice.presentation.ui.comp_funs.TaskTimePickerDialog
import com.codexdroid.officetoffice.presentation.ui.comp_funs.TasksItem
import com.codexdroid.officetoffice.presentation.ui.comp_funs.UsernameDialog
import com.codexdroid.officetoffice.presentation.ui.comp_funs.YourTasksHeader
import com.codexdroid.officetoffice.presentation.ui.navigations.Screens
import com.codexdroid.officetoffice.presentation.viewmodels.TaskViewModel
import com.codexdroid.officetoffice.utils.AppConstants
import com.codexdroid.officetoffice.utils.AppConstants.getUbuntuFont
import com.codexdroid.officetoffice.utils.AppConstants.to12HourFormat
import com.codexdroid.officetoffice.utils.OnClickEvents
import com.codexdroid.officetoffice.utils.calculateTotalHours
import kotlin.math.abs

@Composable
fun CheckInOutScreen(
    taskViewModel: TaskViewModel,
    navHostController: NavHostController,
    modifier: Modifier = Modifier
) {
    val checkInTime by taskViewModel.checkInTime.collectAsState()
    val checkOutTime by taskViewModel.checkOutTime.collectAsState()
    val timeFor by taskViewModel.timeFor.collectAsState()
    val tasks by taskViewModel.tasks.collectAsState()
    val reminders by taskViewModel.reminders.collectAsState()
    val officeItems by taskViewModel.officeItems.collectAsState()
    val username by taskViewModel.username.collectAsState()
    val isOnboardingDone by taskViewModel.isOnboardingDone.collectAsState()
    val openNewTaskDialog by taskViewModel.openNewTaskDialogToEdit.collectAsState()
    val selectedTask by taskViewModel.selectedTask.collectAsState()

    var showMenuSheet by remember { mutableStateOf(false) }
    var showUsernameDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = LocalActivity.current
    val vibrator = remember(context) { AppConstants.getVibratorService(context) }

    val showTotalHours = remember(checkInTime, checkOutTime) {
        (checkInTime > 0 && checkOutTime > 0) && (abs(checkInTime - checkOutTime) > 0L)
    }

    val totalHoursText = remember(checkInTime, checkOutTime, showTotalHours) {
        if (showTotalHours) calculateTotalHours(checkInTime, checkOutTime) else ""
    }

    val completedCount = remember(tasks) { tasks.count { it.isDone } }

    LaunchedEffect(openNewTaskDialog.first, selectedTask.createdOn) {
        if (openNewTaskDialog.first) {
            val eventName = if (selectedTask.task.isEmpty()) {
                OnClickEvents.EVENT_TASK_DIALOG_OPEN
            } else {
                OnClickEvents.EVENT_TASK_EDITING
            }
            val screenName = if (selectedTask.task.isEmpty()) {
                "CheckInOutScreen/NewTaskDialog"
            } else {
                "CheckInOutScreen/EditTaskDialog"
            }
            taskViewModel.triggerDataEvent(eventName, screenName)
        }
    }

    LaunchedEffect(isOnboardingDone) {
        if (!isOnboardingDone) {
            taskViewModel.triggerDataEvent(
                OnClickEvents.EVENT_INSTRUCTION_DIALOG_OPEN,
                "CheckInOutScreen/InstructionScreen"
            )
        }
    }

    BackHandler {
        activity?.finish()
    }

    val onResetTimes = {
        vibrator.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
        taskViewModel.updateCheckInTime(0L)
        taskViewModel.updateCheckOutTime(0L)
        taskViewModel.triggerDataEvent(OnClickEvents.EVENT_CLEAR_CHECK_IN_OUT_TIME, "CheckInOutScreen")
    }

    val onCheckInClick = {
        taskViewModel.updateCheckInTime(System.currentTimeMillis())
        taskViewModel.triggerDataEvent(OnClickEvents.EVENT_CHECK_IN, "CheckInOutScreen")
    }

    val onCheckInLongClick = {
        vibrator.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
        taskViewModel.updateTimeFor("AM")
    }

    val onCheckOutClick = {
        taskViewModel.updateCheckOutTime(System.currentTimeMillis())
        taskViewModel.triggerDataEvent(OnClickEvents.EVENT_CHECK_OUT, "CheckInOutScreen")
    }

    val onCheckOutLongClick = {
        vibrator.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
        taskViewModel.updateTimeFor("PM")
    }

    val onNavigateReminder = {
        navHostController.navigate(Screens.NotificationScreen.route)
    }

    val onNavigateOfficeItems = {
        navHostController.navigate(Screens.OfficeItemsScreen.route)
    }

    val onAddNewTask = {
        taskViewModel.updateSelectedTask(TaskData())
        taskViewModel.updateOpenNewTaskDialogToEdit(isOpen = true, forEdit = false)
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        color = Color.White
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                .navigationBarsPadding()
        ) {
            val availableWidth = maxWidth
            val isWideLayout = availableWidth >= 640.dp

            if (isWideLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.44f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GreetingAndMenuBar(
                            username = username,
                            onGreetingClick = { showUsernameDialog = true },
                            onMenuClick = {
                                showMenuSheet = true
                                taskViewModel.triggerDataEvent(
                                    OnClickEvents.EVENT_BOTTOM_MENU_OPEN,
                                    "CheckInOutScreen"
                                )
                            }
                        )

                        HeaderBrandRow(
                            showTotalHours = showTotalHours,
                            totalHoursText = totalHoursText,
                            onBrandClick = onResetTimes
                        )

                        TimeControlRow(
                            checkInTime = checkInTime,
                            checkOutTime = checkOutTime,
                            reminderCount = reminders.size,
                            compact = false,
                            onCheckInClick = onCheckInClick,
                            onCheckInLongClick = onCheckInLongClick,
                            onCheckOutClick = onCheckOutClick,
                            onCheckOutLongClick = onCheckOutLongClick,
                            onRemindMeClick = onNavigateReminder
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.56f)
                            .fillMaxHeight()
                    ) {
                        YourTasksHeader(
                            totalTasks = tasks.size,
                            completedTasks = completedCount,
                            onAddTaskClick = onAddNewTask,
                            onInfoClick = { taskViewModel.makeOnboardingUnDone() }
                        )

                        TaskListSection(
                            tasks = tasks,
                            onCheckClicked = {
                                taskViewModel.updateIsDone(it)
                                taskViewModel.triggerDataEvent(
                                    OnClickEvents.EVENT_TASK_COMPLETED,
                                    "CheckInOutScreen"
                                )
                            },
                            onEditClicked = {
                                taskViewModel.updateSelectedTask(it)
                                taskViewModel.updateOpenNewTaskDialogToEdit(isOpen = true, forEdit = true)
                            },
                            onDeleteClicked = {
                                taskViewModel.deleteTask(it)
                                taskViewModel.triggerDataEvent(
                                    OnClickEvents.EVENT_TASK_DELETED,
                                    "CheckInOutScreen"
                                )
                            },
                            onRemindClicked = { task ->
                                taskViewModel.setPendingReminderPrefill("Task Reminder", task.task)
                                onNavigateReminder()
                            },
                            onRenewClicked = { task ->
                                taskViewModel.renewTask(task)
                                taskViewModel.triggerDataEvent(
                                    OnClickEvents.EVENT_TASK_RENEWED,
                                    "CheckInOutScreen"
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    GreetingAndMenuBar(
                        username = username,
                        onGreetingClick = { showUsernameDialog = true },
                        onMenuClick = {
                            showMenuSheet = true
                            taskViewModel.triggerDataEvent(
                                OnClickEvents.EVENT_BOTTOM_MENU_OPEN,
                                "CheckInOutScreen"
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    HeaderBrandRow(
                        showTotalHours = showTotalHours,
                        totalHoursText = totalHoursText,
                        onBrandClick = onResetTimes
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TimeControlRow(
                        checkInTime = checkInTime,
                        checkOutTime = checkOutTime,
                        reminderCount = reminders.size,
                        compact = availableWidth < 380.dp,
                        onCheckInClick = onCheckInClick,
                        onCheckInLongClick = onCheckInLongClick,
                        onCheckOutClick = onCheckOutClick,
                        onCheckOutLongClick = onCheckOutLongClick,
                        onRemindMeClick = onNavigateReminder
                    )

                    YourTasksHeader(
                        totalTasks = tasks.size,
                        completedTasks = completedCount,
                        onAddTaskClick = onAddNewTask,
                        onInfoClick = { taskViewModel.makeOnboardingUnDone() }
                    )

                    TaskListSection(
                        tasks = tasks,
                        onCheckClicked = {
                            taskViewModel.updateIsDone(it)
                            taskViewModel.triggerDataEvent(
                                OnClickEvents.EVENT_TASK_COMPLETED,
                                "CheckInOutScreen"
                            )
                        },
                        onEditClicked = {
                            taskViewModel.updateSelectedTask(it)
                            taskViewModel.updateOpenNewTaskDialogToEdit(isOpen = true, forEdit = true)
                        },
                        onDeleteClicked = {
                            taskViewModel.deleteTask(it)
                            taskViewModel.triggerDataEvent(
                                OnClickEvents.EVENT_TASK_DELETED,
                                "CheckInOutScreen"
                            )
                        },
                        onRemindClicked = { task ->
                            taskViewModel.setPendingReminderPrefill("Task Reminder", task.task)
                            onNavigateReminder()
                        },
                        onRenewClicked = { task ->
                            taskViewModel.renewTask(task)
                            taskViewModel.triggerDataEvent(
                                OnClickEvents.EVENT_TASK_RENEWED,
                                "CheckInOutScreen"
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (timeFor.isNotEmpty()) {
        TaskTimePickerDialog(
            timeFor = timeFor,
            initialTimestamp = if (timeFor == "AM") checkInTime else checkOutTime,
            onDismissRequest = { taskViewModel.updateTimeFor("") },
            onTimeSelected = {
                if (timeFor == "AM") taskViewModel.updateCheckInTime(it)
                else taskViewModel.updateCheckOutTime(it)
                taskViewModel.updateTimeFor("")
            }
        )
    }

    if (openNewTaskDialog.first) {
        NewTaskDialog(
            taskData = selectedTask,
            onVoiceUsed = {
                taskViewModel.triggerDataEvent(
                    OnClickEvents.EVENT_VOICE_TO_TEXT_USED,
                    "CheckInOutScreen/NewTaskDialog"
                )
            },
            onDismiss = {
                taskViewModel.updateOpenNewTaskDialogToEdit(
                    isOpen = false,
                    forEdit = openNewTaskDialog.second
                )
            },
            onConfirm = { taskText ->
                if (selectedTask.task.isEmpty()) {
                    val taskData = TaskData(0, taskText, System.currentTimeMillis(), false)
                    taskViewModel.insertTask(taskData)
                    taskViewModel.triggerDataEvent(OnClickEvents.EVENT_TASK_ADDED, "CheckInOutScreen")
                } else {
                    val taskData = TaskData(
                        id = selectedTask.id,
                        task = taskText,
                        createdOn = selectedTask.createdOn,
                        isDone = selectedTask.isDone
                    )
                    taskViewModel.updateTask(taskData)
                    taskViewModel.triggerDataEvent(OnClickEvents.EVENT_TASK_UPDATED, "CheckInOutScreen")
                }
                taskViewModel.updateSelectedTask(TaskData())
                taskViewModel.updateOpenNewTaskDialogToEdit(isOpen = false, forEdit = false)
            }
        )
    }

    if (showMenuSheet) {
        MenuBottomSheet(
            activeReminderCount = reminders.size,
            completedTaskCount = completedCount,
            officeItemCount = officeItems.size,
            currentUsername = username,
            onDismiss = { showMenuSheet = false },
            onStampCheckIn = onCheckInClick,
            onStampCheckOut = onCheckOutClick,
            onPickCheckIn = { taskViewModel.updateTimeFor("AM") },
            onPickCheckOut = { taskViewModel.updateTimeFor("PM") },
            onResetTimes = onResetTimes,
            onNewTask = onAddNewTask,
            onRenewCompletedTasks = {
                tasks.filter { it.isDone }.forEach { taskViewModel.renewTask(it) }
                taskViewModel.triggerDataEvent(OnClickEvents.EVENT_TASK_RENEWED, "MenuBottomSheet")
            },
            onOpenNotifications = onNavigateReminder,
            onOpenOfficeItems = onNavigateOfficeItems,
            onEditUsername = { showUsernameDialog = true },
            onOpenHiddenTips = { taskViewModel.makeOnboardingUnDone() }
        )
    }

    if (showUsernameDialog) {
        UsernameDialog(
            currentUsername = username,
            onDismiss = { showUsernameDialog = false },
            onSave = { name ->
                taskViewModel.saveUsername(name)
                taskViewModel.triggerDataEvent(OnClickEvents.EVENT_USERNAME_SAVED, "CheckInOutScreen")
            }
        )
    }

    if (!isOnboardingDone) {
        OnBoardingDialog { taskViewModel.makeOnboardingDone() }
    }
}

@Composable
private fun GreetingAndMenuBar(
    username: String,
    onGreetingClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val greeting = remember(username) {
        if (username.isNotBlank()) "Hello, $username" else "Hello there"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = greeting,
            fontSize = 14.sp,
            fontFamily = getUbuntuFont(true),
            color = Color.Black.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onGreetingClick)
                .padding(horizontal = 4.dp, vertical = 4.dp)
        )

        FilledTonalButton(
            onClick = onMenuClick,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Menu",
                fontSize = 12.sp,
                fontFamily = getUbuntuFont(true)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeaderBrandRow(
    showTotalHours: Boolean,
    totalHoursText: String,
    onBrandClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val brandScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "brandScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (showTotalHours) Arrangement.SpaceBetween else Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .graphicsLayer {
                    scaleX = brandScale
                    scaleY = brandScale
                }
                .clip(RoundedCornerShape(12.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onBrandClick
                )
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.logo_office),
                contentDescription = "Office Toffice Logo",
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Office Toffice",
                color = Color.Black,
                fontFamily = getUbuntuFont(true),
                fontSize = 24.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        AnimatedVisibility(
            visible = showTotalHours,
            enter = fadeIn(tween(240)) + scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.9f)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                AnimatedContent(
                    targetState = totalHoursText,
                    transitionSpec = {
                        (slideInVertically { -it / 2 } + fadeIn(tween(200)))
                            .togetherWith(slideOutVertically { it / 2 } + fadeOut(tween(150)))
                    },
                    label = "totalHoursValue"
                ) { text ->
                    Text(
                        text = text,
                        color = Color.Black,
                        style = TextStyle(
                            fontFamily = getUbuntuFont(true),
                            fontSize = 28.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeControlRow(
    checkInTime: Long,
    checkOutTime: Long,
    reminderCount: Int,
    compact: Boolean,
    onCheckInClick: () -> Unit,
    onCheckInLongClick: () -> Unit,
    onCheckOutClick: () -> Unit,
    onCheckOutLongClick: () -> Unit,
    onRemindMeClick: () -> Unit
) {
    if (compact) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimeStampCard(
                    label = "Check-In",
                    period = "AM",
                    timestamp = checkInTime,
                    onClick = onCheckInClick,
                    onLongClick = onCheckInLongClick,
                    modifier = Modifier.weight(1f)
                )
                TimeStampCard(
                    label = "Check-Out",
                    period = "PM",
                    timestamp = checkOutTime,
                    onClick = onCheckOutClick,
                    onLongClick = onCheckOutLongClick,
                    modifier = Modifier.weight(1f)
                )
            }
            RemindMeCard(
                reminderCount = reminderCount,
                onClick = onRemindMeClick,
                horizontal = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TimeStampCard(
                label = "Check-In",
                period = "AM",
                timestamp = checkInTime,
                onClick = onCheckInClick,
                onLongClick = onCheckInLongClick,
                modifier = Modifier.weight(1f)
            )

            RemindMeCard(
                reminderCount = reminderCount,
                onClick = onRemindMeClick,
                horizontal = false,
                modifier = Modifier.widthIn(min = 84.dp)
            )

            TimeStampCard(
                label = "Check-Out",
                period = "PM",
                timestamp = checkOutTime,
                onClick = onCheckOutClick,
                onLongClick = onCheckOutLongClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TimeStampCard(
    label: String,
    period: String,
    timestamp: Long,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRecorded = timestamp > 0L
    val formattedTime = remember(timestamp) { timestamp.to12HourFormat() }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "timeCardScale"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isRecorded) {
            MaterialTheme.colorScheme.primary
        } else {
            Color.Black.copy(alpha = 0.28f)
        },
        animationSpec = tween(220),
        label = "timeCardBorder"
    )

    val containerColor by animateColorAsState(
        targetValue = if (isRecorded) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        } else {
            Color.White
        },
        animationSpec = tween(220),
        label = "timeCardBg"
    )

    OutlinedCard(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isRecorded) 1.5.dp else 1.dp, borderColor),
        colors = CardDefaults.outlinedCardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontFamily = getUbuntuFont(false),
                color = Color.Black.copy(alpha = 0.72f),
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                AnimatedContent(
                    targetState = formattedTime,
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn(tween(180)))
                            .togetherWith(slideOutVertically { -it / 2 } + fadeOut(tween(140)))
                    },
                    label = "timeDigits"
                ) { timeText ->
                    Text(
                        text = timeText,
                        style = TextStyle(
                            fontSize = 30.sp,
                            fontFamily = getUbuntuFont(true),
                            fontFeatureSettings = "tnum",
                            color = Color.Black
                        ),
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = period,
                    fontSize = 13.sp,
                    fontFamily = getUbuntuFont(true),
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RemindMeCard(
    reminderCount: Int,
    onClick: () -> Unit,
    horizontal: Boolean,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "remindScale"
    )

    OutlinedCard(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.Black),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
    ) {
        if (horizontal) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add_notification),
                    contentDescription = "Notification Icon",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (reminderCount > 0) "Remind me ($reminderCount active)" else "Remind me",
                    fontFamily = getUbuntuFont(true),
                    fontSize = 13.sp,
                    color = Color.Black
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add_notification),
                    contentDescription = "Notification Icon",
                    tint = Color.Black,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (reminderCount > 0) "Remind ($reminderCount)" else "Remind me",
                    fontFamily = getUbuntuFont(false),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    color = Color.Black,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TaskListSection(
    tasks: List<TaskData>,
    onCheckClicked: (TaskData) -> Unit,
    onEditClicked: (TaskData) -> Unit,
    onDeleteClicked: (TaskData) -> Unit,
    onRemindClicked: (TaskData) -> Unit,
    onRenewClicked: (TaskData) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = tasks.isEmpty(),
        enter = fadeIn(tween(240)) + expandVertically(),
        exit = fadeOut(tween(180)) + shrinkVertically(),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_edit_note),
                contentDescription = null,
                tint = Color.Black.copy(alpha = 0.28f),
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "No tasks yet",
                fontFamily = getUbuntuFont(true),
                fontSize = 16.sp,
                color = Color.Black.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tap New Task or press Volume Down to add one",
                fontFamily = getUbuntuFont(false),
                fontSize = 13.sp,
                color = Color.Black.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }

    AnimatedVisibility(
        visible = tasks.isNotEmpty(),
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(180)),
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
        ) {
            items(
                items = tasks,
                key = { it.createdOn },
                contentType = { "task_item" }
            ) { task ->
                TasksItem(
                    taskData = task,
                    onCheckClicked = onCheckClicked,
                    onEditClicked = onEditClicked,
                    onDeleteClicked = onDeleteClicked,
                    onRemindClicked = onRemindClicked,
                    onRenewClicked = onRenewClicked,
                    modifier = Modifier.animateItem(
                        fadeInSpec = tween(220),
                        placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        fadeOutSpec = tween(180)
                    )
                )
            }
        }
    }
}
