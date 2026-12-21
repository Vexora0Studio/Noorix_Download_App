package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.NoorixAiAssistant
import com.example.data.repository.AiTelemetryState

@Composable
fun AiV4ModelAndTelemetryBar(
    isAr: Boolean,
    selectedModel: String,
    telemetry: AiTelemetryState,
    searchActive: Boolean,
    onToggleSearch: () -> Unit,
    onSelectModel: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    FilterChip(
                        selected = selectedModel == NoorixAiAssistant.DEFAULT_MODEL,
                        onClick = { onSelectModel(NoorixAiAssistant.DEFAULT_MODEL) },
                        label = {
                            Text(
                                text = "Gemini 4 Hydrogen",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("ai_model_4_hydrogen")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedModel == NoorixAiAssistant.FALLBACK_FLASH_MODEL,
                        onClick = { onSelectModel(NoorixAiAssistant.FALLBACK_FLASH_MODEL) },
                        label = {
                            Text(
                                text = "Gemini 3.8 Flash",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("ai_model_38_flash")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedModel == NoorixAiAssistant.FAST_LITE_MODEL,
                        onClick = { onSelectModel(NoorixAiAssistant.FAST_LITE_MODEL) },
                        label = {
                            Text(
                                text = if (isAr) "3.5 Lite السريع" else "3.5 Flash Lite",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("ai_model_35_lite")
                    )
                }
            }
            IconButton(
                onClick = onToggleSearch,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("ai_search_toggle_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = if (isAr) "بحث في المحادثة" else "Search chat",
                    tint = if (searchActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (telemetry.totalRequests > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_telemetry_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAr) {
                            "الاستجابة: ${telemetry.lastLatencyMs}ms • المتوسط: ${telemetry.avgLatencyMs}ms • الطلبات: ${telemetry.totalRequests}"
                        } else {
                            "Latency: ${telemetry.lastLatencyMs}ms • Avg: ${telemetry.avgLatencyMs}ms • Requests: ${telemetry.totalRequests}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun AiInChatSearchField(
    isAr: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        label = { Text(if (isAr) "ابحث داخل هذه المحادثة..." else "Search messages in this chat...") },
        trailingIcon = {
            IconButton(onClick = onCloseSearch) {
                Icon(Icons.Default.Close, contentDescription = if (isAr) "إغلاق البحث" else "Close Search")
            }
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .testTag("ai_chat_search_input")
    )
}

@Composable
fun AiRenameSessionDialog(
    isAr: Boolean,
    initialTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isAr) "إعادة تسمية المحادثة" else "Rename Conversation") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 60) title = it },
                singleLine = true,
                label = { Text(if (isAr) "عنوان المحادثة" else "Session Title") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_rename_session_input")
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (title.isNotBlank()) onConfirm(title.trim()) },
                enabled = title.isNotBlank()
            ) {
                Text(if (isAr) "حفظ" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isAr) "إلغاء" else "Cancel")
            }
        }
    )
}
