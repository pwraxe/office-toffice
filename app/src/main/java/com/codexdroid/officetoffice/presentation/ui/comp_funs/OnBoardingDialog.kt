package com.codexdroid.officetoffice.presentation.ui.comp_funs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codexdroid.officetoffice.R
import com.codexdroid.officetoffice.utils.AppConstants
import kotlinx.coroutines.launch

private val ONBOARDING_ITEMS = listOf(
    "Check-In & Check-Out" to "Tap Check-In or Check-Out to stamp now, or long-press either card to pick a custom AM/PM time. Total hours auto-calculate and stay saved even if you close the app.",
    "Tap Office Toffice Title" to "Hidden reset shortcut: tap the Office Toffice header anytime to clear Check-In and Check-Out times for a new session.",
    "Device Volume Keys" to "Press Volume Down anytime to add a new task quickly, or Volume Up to reopen this hidden tips & guide sheet.",
    "Task Remind & Renew" to "Tap the bell icon on any task to pre-fill a reminder, or tap Renew on completed tasks to bring them back for today.",
    "Voice-to-Text & Quick Reminders" to "Use the Mic button to dictate tasks or reminders, pick Today/Tomorrow or +15m/+1hr/+2hr chips, enable Daily repeat, and view or cancel active reminders anytime.",
    "Quick Menu & Office Bag" to "Open Menu to switch between Time, Tasks, Notifications, and Other — including your tag-based Bring to Office checklist and custom greeting."
)

@Preview
@Composable
fun OnBoardPreview() {
    OnBoardingDialog(onUnderstoodClicked = {})
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnBoardingDialog(
    onUnderstoodClicked: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = {
            scope.launch {
                sheetState.hide()
                onUnderstoodClicked()
            }
        },
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_office),
                    contentDescription = "Office Toffice Logo",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Quick Guide & Hidden Tips",
                    fontSize = 20.sp,
                    fontFamily = AppConstants.getUbuntuFont(true),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            ONBOARDING_ITEMS.forEach { (title, description) ->
                InfoCard(spanText = title, end = description)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    scope.launch {
                        sheetState.hide()
                        onUnderstoodClicked()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Okay, I got it",
                    fontFamily = AppConstants.getUbuntuFont(true),
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun InfoCard(
    spanText: String,
    end: String
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.14f))
    ) {
        Text(
            text = buildAnnotatedString {
                if (spanText.isNotEmpty()) {
                    withStyle(
                        style = SpanStyle(
                            fontFamily = AppConstants.getUbuntuFont(true)
                        )
                    ) {
                        append(spanText)
                    }
                    append(" — ")
                }
                append(end)
            },
            fontFamily = AppConstants.getUbuntuFont(false),
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}