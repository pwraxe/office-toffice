package com.codexdroid.officetoffice.presentation.ui.comp_funs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codexdroid.officetoffice.utils.AppConstants.getUbuntuFont
import kotlinx.coroutines.launch

enum class MenuCategory(val label: String) {
    TIME("Time"),
    TASKS("Tasks"),
    NOTIFICATIONS("Notifications"),
    OTHER("Other")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuBottomSheet(
    activeReminderCount: Int,
    completedTaskCount: Int,
    officeItemCount: Int,
    currentUsername: String,
    onDismiss: () -> Unit,
    onStampCheckIn: () -> Unit,
    onStampCheckOut: () -> Unit,
    onPickCheckIn: () -> Unit,
    onPickCheckOut: () -> Unit,
    onResetTimes: () -> Unit,
    onNewTask: () -> Unit,
    onRenewCompletedTasks: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenOfficeItems: () -> Unit,
    onEditUsername: () -> Unit,
    onOpenHiddenTips: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var selectedCategory by remember { mutableStateOf(MenuCategory.TIME) }

    val closeAndRun: (() -> Unit) -> Unit = { action ->
        scope.launch {
            sheetState.hide()
            onDismiss()
            action()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = "Quick Menu",
                fontSize = 20.sp,
                fontFamily = getUbuntuFont(true),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuCategory.entries.forEach { category ->
                    val selected = selectedCategory == category
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category.label,
                                fontSize = 12.sp,
                                fontFamily = getUbuntuFont(selected),
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = selectedCategory,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "menuCategoryContent"
            ) { category ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (category) {
                        MenuCategory.TIME -> {
                            MenuActionRow(
                                title = "Stamp Check-In Now",
                                subtitle = "Record current time as Check-In",
                                onClick = { closeAndRun(onStampCheckIn) }
                            )
                            MenuActionRow(
                                title = "Stamp Check-Out Now",
                                subtitle = "Record current time and calculate hours",
                                onClick = { closeAndRun(onStampCheckOut) }
                            )
                            MenuActionRow(
                                title = "Pick Custom Check-In (AM)",
                                subtitle = "Open AM/PM time picker for Check-In",
                                onClick = { closeAndRun(onPickCheckIn) }
                            )
                            MenuActionRow(
                                title = "Pick Custom Check-Out (PM)",
                                subtitle = "Open AM/PM time picker for Check-Out",
                                onClick = { closeAndRun(onPickCheckOut) }
                            )
                            MenuActionRow(
                                title = "Reset Check-In & Check-Out",
                                subtitle = "Clear today's session to 00:00",
                                onClick = { closeAndRun(onResetTimes) }
                            )
                        }

                        MenuCategory.TASKS -> {
                            MenuActionRow(
                                title = "Add New Task",
                                subtitle = "Create a task by typing or voice-to-text",
                                onClick = { closeAndRun(onNewTask) }
                            )
                            if (completedTaskCount > 0) {
                                MenuActionRow(
                                    title = "Renew Completed Tasks ($completedTaskCount)",
                                    subtitle = "Clone finished tasks as active tasks for today",
                                    onClick = { closeAndRun(onRenewCompletedTasks) }
                                )
                            }
                        }

                        MenuCategory.NOTIFICATIONS -> {
                            MenuActionRow(
                                title = "Set & Manage Reminders",
                                subtitle = if (activeReminderCount > 0) {
                                    "$activeReminderCount scheduled reminder(s) active"
                                } else {
                                    "Quick chips, daily repeats, and scheduled list"
                                },
                                onClick = { closeAndRun(onOpenNotifications) }
                            )
                        }

                        MenuCategory.OTHER -> {
                            MenuActionRow(
                                title = "Bring to Office Checklist ($officeItemCount)",
                                subtitle = "Tag-based items to carry to office (custom tags supported)",
                                onClick = { closeAndRun(onOpenOfficeItems) }
                            )
                            MenuActionRow(
                                title = if (currentUsername.isEmpty()) "Set Your Username" else "Change Username ($currentUsername)",
                                subtitle = "Personalize the greeting on your home screen",
                                onClick = { closeAndRun(onEditUsername) }
                            )
                            MenuActionRow(
                                title = "Hidden Features & Shortcuts",
                                subtitle = "View volume button shortcuts, gestures, and tips",
                                onClick = { closeAndRun(onOpenHiddenTips) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MenuActionRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontFamily = getUbuntuFont(true),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontFamily = getUbuntuFont(false),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
        }
    }
}
