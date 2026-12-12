package com.codexdroid.officetoffice.presentation.ui.comp_funs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codexdroid.officetoffice.utils.AppConstants

@Composable
fun YourTasksHeader(
    totalTasks: Int = 0,
    completedTasks: Int = 0,
    onAddTaskClick: () -> Unit = {},
    onInfoClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tintPrimary = MaterialTheme.colorScheme.onSecondaryContainer

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HairlineDivider(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            ThreeDots()
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Your Tasks",
                fontSize = 16.sp,
                fontFamily = AppConstants.getUbuntuFont(true),
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(8.dp))
            ThreeDots()
            Spacer(modifier = Modifier.width(8.dp))
            HairlineDivider(modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onInfoClick,
                    modifier = Modifier
                        .size(40.dp)
                        .semantics { contentDescription = "App Instructions" }
                ) {
                    InfoCircleIcon(
                        color = Color.Black.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(
                    visible = totalTasks > 0,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = "$completedTasks / $totalTasks done",
                        fontSize = 12.sp,
                        fontFamily = AppConstants.getUbuntuFont(false),
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            FilledTonalButton(
                onClick = onAddTaskClick,
                shape = RoundedCornerShape(10.dp)
            ) {
                PlusIcon(
                    color = tintPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "New Task",
                    fontSize = 13.sp,
                    fontFamily = AppConstants.getUbuntuFont(true)
                )
            }
        }
    }
}

@Composable
private fun InfoCircleIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        drawCircle(
            color = color,
            radius = size.minDimension / 2f - stroke / 2f,
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = color,
            radius = 1.2.dp.toPx(),
            center = Offset(size.width / 2f, size.height * 0.30f)
        )
        drawLine(
            color = color,
            start = Offset(size.width / 2f, size.height * 0.44f),
            end = Offset(size.width / 2f, size.height * 0.72f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PlusIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val pad = size.minDimension * 0.15f
        drawLine(
            color = color,
            start = Offset(size.width / 2f, pad),
            end = Offset(size.width / 2f, size.height - pad),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(pad, size.height / 2f),
            end = Offset(size.width - pad, size.height / 2f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(modifier = modifier.height(1.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
            drawLine(
                color = Color.Black.copy(alpha = 0.85f),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = size.height
            )
        }
    }
}

@Composable
private fun ThreeDots() {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) {
            Canvas(modifier = Modifier.size(4.dp)) {
                drawCircle(
                    color = Color.Black,
                    radius = size.minDimension / 2f
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun YouTasksHeaderPreview() {
    YourTasksHeader(totalTasks = 4, completedTasks = 2)
}
