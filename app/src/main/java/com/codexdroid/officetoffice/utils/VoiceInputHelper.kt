package com.codexdroid.officetoffice.utils

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun rememberVoiceInputLauncher(
    prompt: String = "Speak now",
    onResult: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = matches?.firstOrNull()?.trim().orEmpty()
            if (text.isNotEmpty()) {
                onResult(text)
            }
        }
    }

    return {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
        }
        runCatching {
            launcher.launch(intent)
        }.onFailure {
            Toast.makeText(
                context,
                "Voice input is not available on this device",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

@Composable
fun MicIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        val micW = size.width * 0.34f
        val micH = size.height * 0.48f
        val left = (size.width - micW) / 2f
        val top = size.height * 0.12f

        drawRoundRect(
            color = color,
            topLeft = Offset(left, top),
            size = Size(micW, micH),
            cornerRadius = CornerRadius(micW / 2f, micW / 2f),
            style = Stroke(width = stroke)
        )

        val arcW = size.width * 0.62f
        val arcLeft = (size.width - arcW) / 2f
        val arcTop = size.height * 0.28f
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(arcLeft, arcTop),
            size = Size(arcW, size.height * 0.44f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        val cx = size.width / 2f
        drawLine(
            color = color,
            start = Offset(cx, size.height * 0.72f),
            end = Offset(cx, size.height * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(cx - size.width * 0.18f, size.height * 0.88f),
            end = Offset(cx + size.width * 0.18f, size.height * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
