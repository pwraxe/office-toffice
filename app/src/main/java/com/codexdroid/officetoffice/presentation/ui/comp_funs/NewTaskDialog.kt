package com.codexdroid.officetoffice.presentation.ui.comp_funs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.codexdroid.officetoffice.data.model.TaskData
import com.codexdroid.officetoffice.utils.AppConstants
import com.codexdroid.officetoffice.utils.MicIcon
import com.codexdroid.officetoffice.utils.rememberVoiceInputLauncher

@Composable
fun NewTaskDialog(
    taskData: TaskData = TaskData(),
    onVoiceUsed: () -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val isForAdd = taskData.task.isEmpty()
    var textInput by remember(taskData.createdOn, taskData.task) {
        mutableStateOf(taskData.task)
    }

    val launchVoice = rememberVoiceInputLauncher(prompt = "Speak your task") { spoken ->
        textInput = if (textInput.isBlank()) spoken else "${textInput.trim()} $spoken"
        onVoiceUsed()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 460.dp)
                .imePadding(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isForAdd) "Hey, your stuff" else "Update your stuff",
                        fontSize = 20.sp,
                        fontFamily = AppConstants.getUbuntuFont(true),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    FilledTonalIconButton(
                        onClick = launchVoice,
                        modifier = Modifier.size(40.dp)
                    ) {
                        MicIcon(
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = {
                        Text(
                            text = "Type here or tap mic to speak...",
                            fontFamily = AppConstants.getUbuntuFont(false)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    shape = RoundedCornerShape(14.dp),
                    maxLines = 8,
                    textStyle = TextStyle(
                        fontFamily = AppConstants.getUbuntuFont(false),
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Cancel",
                            fontFamily = AppConstants.getUbuntuFont(false)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        enabled = textInput.trim().isNotEmpty(),
                        onClick = {
                            onConfirm(textInput.trim())
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isForAdd) "Add" else "Update",
                            fontFamily = AppConstants.getUbuntuFont(true)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewCustomInputDialog() {
    NewTaskDialog(
        onDismiss = {},
        onConfirm = {}
    )
}
