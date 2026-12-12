package com.codexdroid.officetoffice.presentation.ui.comp_funs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codexdroid.officetoffice.R
import com.codexdroid.officetoffice.data.model.TaskData
import com.codexdroid.officetoffice.utils.AppConstants

private val TaskCheckedGreen = Color(0xFF75DB42)
private val TaskUncheckedRed = Color(0xFFFF0000)

@Preview(showBackground = true)
@Composable
fun TaskItemPreview() {
    TasksItem(
        taskData = TaskData(
            id = 0,
            task = "Perform Click Event on Monday and release quality time for developers working cleanly.",
            createdOn = System.currentTimeMillis(),
            isDone = true
        ),
        onCheckClicked = {},
        onEditClicked = {},
        onDeleteClicked = {},
        onRemindClicked = {},
        onRenewClicked = {}
    )
}

@Composable
fun TasksItem(
    taskData: TaskData,
    onCheckClicked: (TaskData) -> Unit,
    onEditClicked: (TaskData) -> Unit,
    onDeleteClicked: (TaskData) -> Unit,
    onRemindClicked: (TaskData) -> Unit = {},
    onRenewClicked: (TaskData) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val formattedTimestamp = remember(taskData.createdOn) {
        AppConstants.formatTime(taskData.createdOn)
    }

    val containerColor by animateColorAsState(
        targetValue = if (taskData.isDone) {
            TaskCheckedGreen.copy(alpha = 0.06f)
        } else {
            Color.White
        },
        animationSpec = tween(220),
        label = "taskContainerColor"
    )

    val borderColor by animateColorAsState(
        targetValue = if (taskData.isDone) {
            TaskCheckedGreen.copy(alpha = 0.6f)
        } else {
            Color.Black.copy(alpha = 0.24f)
        },
        animationSpec = tween(220),
        label = "taskBorderColor"
    )

    val checkScale by animateFloatAsState(
        targetValue = if (taskData.isDone) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "taskCheckScale"
    )

    val textColor by animateColorAsState(
        targetValue = if (taskData.isDone) Color.Black.copy(alpha = 0.55f) else Color.Black,
        animationSpec = tween(200),
        label = "taskTextColor"
    )

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.outlinedCardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, top = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 2.dp,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = formattedTimestamp,
                        fontFamily = AppConstants.getUbuntuFont(true),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedVisibility(visible = taskData.isDone) {
                        TextButton(onClick = { onRenewClicked(taskData) }) {
                            Text(
                                text = "Renew",
                                fontSize = 12.sp,
                                fontFamily = AppConstants.getUbuntuFont(true)
                            )
                        }
                    }

                    IconButton(onClick = { onRemindClicked(taskData) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add_notification),
                            contentDescription = "Set reminder for task",
                            tint = Color.Black.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { onEditClicked(taskData) },
                        enabled = !taskData.isDone
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_edit_note),
                            contentDescription = "Edit note",
                            tint = if (taskData.isDone) {
                                Color.Black.copy(alpha = 0.25f)
                            } else {
                                Color.Black
                            }
                        )
                    }

                    IconButton(onClick = { onDeleteClicked(taskData) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete),
                            contentDescription = "Delete note",
                            tint = TaskUncheckedRed
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onCheckClicked(taskData) }
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Crossfade(
                    targetState = taskData.isDone,
                    animationSpec = tween(180),
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .graphicsLayer {
                            scaleX = checkScale
                            scaleY = checkScale
                        },
                    label = "taskCheckIcon"
                ) { isDone ->
                    Icon(
                        painter = painterResource(
                            if (isDone) R.drawable.ic_checked else R.drawable.ic_uncheck
                        ),
                        contentDescription = if (isDone) "Task completed" else "Task pending",
                        modifier = Modifier.size(20.dp),
                        tint = if (isDone) TaskCheckedGreen else TaskUncheckedRed
                    )
                }

                Spacer(modifier = Modifier.size(10.dp))

                Text(
                    text = taskData.task,
                    fontFamily = AppConstants.getUbuntuFont(false),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = textColor,
                    textDecoration = if (taskData.isDone) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}