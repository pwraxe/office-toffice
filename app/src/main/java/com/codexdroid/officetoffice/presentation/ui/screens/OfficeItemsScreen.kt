package com.codexdroid.officetoffice.presentation.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavHostController
import com.codexdroid.officetoffice.R
import com.codexdroid.officetoffice.data.model.OfficeItemData
import com.codexdroid.officetoffice.presentation.viewmodels.TaskViewModel
import com.codexdroid.officetoffice.utils.AppConstants.getUbuntuFont
import com.codexdroid.officetoffice.utils.MicIcon
import com.codexdroid.officetoffice.utils.OnClickEvents
import com.codexdroid.officetoffice.utils.rememberVoiceInputLauncher

private val ItemPackedGreen = Color(0xFF75DB42)

@Composable
fun OfficeItemsScreen(
    navHostController: NavHostController,
    taskViewModel: TaskViewModel
) {
    val items by taskViewModel.officeItems.collectAsState()
    val tags by taskViewModel.itemTags.collectAsState()

    var itemInput by remember { mutableStateOf("") }
    var selectedAddTag by remember(tags) { mutableStateOf(tags.firstOrNull() ?: "Work") }
    var activeFilterTag by remember { mutableStateOf("All") }
    var showAddTagDialog by remember { mutableStateOf(false) }

    val filteredItems = remember(items, activeFilterTag) {
        if (activeFilterTag == "All") items
        else items.filter { it.tag.equals(activeFilterTag, ignoreCase = true) }
    }

    val packedCount = remember(items) { items.count { it.isPacked } }

    val launchVoice = rememberVoiceInputLauncher(prompt = "Speak item to bring") { spoken ->
        itemInput = if (itemInput.isBlank()) spoken else "${itemInput.trim()} $spoken"
        taskViewModel.triggerDataEvent(OnClickEvents.EVENT_VOICE_TO_TEXT_USED, "OfficeItemsScreen")
    }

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
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { navHostController.popBackStack() },
                            modifier = Modifier.semantics { contentDescription = "Back" }
                        ) {
                            ItemsBackArrow(
                                color = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Bring to Office",
                                fontSize = 21.sp,
                                fontFamily = getUbuntuFont(true),
                                color = Color.Black
                            )
                            Text(
                                text = "$packedCount / ${items.size} packed",
                                fontSize = 12.sp,
                                fontFamily = getUbuntuFont(false),
                                color = Color.Black.copy(alpha = 0.6f)
                            )
                        }
                    }

                    if (packedCount > 0) {
                        TextButton(onClick = { taskViewModel.unpackAllOfficeItems() }) {
                            Text(
                                text = "Unpack All",
                                fontSize = 12.sp,
                                fontFamily = getUbuntuFont(true)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Add New Item Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = itemInput,
                        onValueChange = { itemInput = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Item to bring (e.g. Laptop, ID Card)...",
                                fontFamily = getUbuntuFont(false),
                                fontSize = 13.sp
                            )
                        },
                        trailingIcon = {
                            FilledTonalIconButton(
                                onClick = launchVoice,
                                modifier = Modifier.size(34.dp)
                            ) {
                                MicIcon(
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        textStyle = TextStyle(
                            fontFamily = getUbuntuFont(false),
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        enabled = itemInput.trim().isNotEmpty(),
                        onClick = {
                            taskViewModel.addOfficeItem(itemInput, selectedAddTag)
                            taskViewModel.triggerDataEvent(
                                OnClickEvents.EVENT_OFFICE_ITEM_ADDED,
                                "OfficeItemsScreen"
                            )
                            itemInput = ""
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text(
                            text = "Add",
                            fontFamily = getUbuntuFont(true)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tag Selector for Adding + Custom Tag Creation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tag:",
                        fontSize = 12.sp,
                        fontFamily = getUbuntuFont(true),
                        color = Color.Black.copy(alpha = 0.65f)
                    )
                    tags.forEach { tag ->
                        FilterChip(
                            selected = selectedAddTag == tag,
                            onClick = { selectedAddTag = tag },
                            label = {
                                Text(
                                    text = tag,
                                    fontSize = 12.sp,
                                    fontFamily = getUbuntuFont(selectedAddTag == tag)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    AssistChip(
                        onClick = { showAddTagDialog = true },
                        label = {
                            Text(
                                text = "+ Custom Tag",
                                fontSize = 12.sp,
                                fontFamily = getUbuntuFont(true)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Filter by Tag Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter:",
                        fontSize = 12.sp,
                        fontFamily = getUbuntuFont(true),
                        color = Color.Black.copy(alpha = 0.65f)
                    )
                    (listOf("All") + tags).forEach { tag ->
                        FilterChip(
                            selected = activeFilterTag == tag,
                            onClick = { activeFilterTag = tag },
                            label = {
                                Text(
                                    text = tag,
                                    fontSize = 12.sp,
                                    fontFamily = getUbuntuFont(activeFilterTag == tag)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No items in ${if (activeFilterTag == "All") "your checklist" else activeFilterTag}. Add items above!",
                            fontSize = 14.sp,
                            fontFamily = getUbuntuFont(false),
                            color = Color.Black.copy(alpha = 0.55f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = filteredItems,
                            key = { it.id },
                            contentType = { "office_item" }
                        ) { item ->
                            OfficeItemRow(
                                item = item,
                                onToggle = {
                                    taskViewModel.toggleOfficeItemPacked(item)
                                    taskViewModel.triggerDataEvent(
                                        OnClickEvents.EVENT_OFFICE_ITEM_PACKED,
                                        "OfficeItemsScreen"
                                    )
                                },
                                onDelete = {
                                    taskViewModel.deleteOfficeItem(item)
                                    taskViewModel.triggerDataEvent(
                                        OnClickEvents.EVENT_OFFICE_ITEM_DELETED,
                                        "OfficeItemsScreen"
                                    )
                                },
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
        }
    }

    if (showAddTagDialog) {
        var newTagInput by remember { mutableStateOf("") }
        Dialog(
            onDismissRequest = { showAddTagDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 380.dp)
                    .imePadding(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "New Custom Tag",
                        fontSize = 18.sp,
                        fontFamily = getUbuntuFont(true)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newTagInput,
                        onValueChange = { newTagInput = it },
                        singleLine = true,
                        placeholder = { Text("e.g. Gym, Medical, Meetings", fontFamily = getUbuntuFont(false)) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddTagDialog = false }) {
                            Text("Cancel", fontFamily = getUbuntuFont(false))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            enabled = newTagInput.trim().isNotEmpty(),
                            onClick = {
                                val clean = newTagInput.trim()
                                taskViewModel.addCustomTag(clean)
                                selectedAddTag = clean
                                showAddTagDialog = false
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Add Tag", fontFamily = getUbuntuFont(true))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficeItemRow(
    item: OfficeItemData,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (item.isPacked) ItemPackedGreen.copy(alpha = 0.65f) else Color.Black.copy(alpha = 0.2f),
        animationSpec = tween(200),
        label = "itemBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (item.isPacked) ItemPackedGreen.copy(alpha = 0.08f) else Color.White,
        animationSpec = tween(200),
        label = "itemBg"
    )

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.outlinedCardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Crossfade(targetState = item.isPacked, label = "itemPackedIcon") { packed ->
                Icon(
                    painter = painterResource(if (packed) R.drawable.ic_checked else R.drawable.ic_uncheck),
                    contentDescription = if (packed) "Packed" else "Not packed",
                    tint = if (packed) ItemPackedGreen else Color(0xFFFF0000),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 15.sp,
                    fontFamily = getUbuntuFont(false),
                    color = if (item.isPacked) Color.Black.copy(alpha = 0.55f) else Color.Black,
                    textDecoration = if (item.isPacked) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = item.tag,
                    fontSize = 11.sp,
                    fontFamily = getUbuntuFont(true),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = "Delete item",
                    tint = Color(0xFFFF0000)
                )
            }
        }
    }
}

@Composable
private fun ItemsBackArrow(color: Color, modifier: Modifier = Modifier) {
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
