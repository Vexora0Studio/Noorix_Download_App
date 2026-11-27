package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiRole
import com.example.security.SecurityGuard
import com.example.ui.components.GlassCard

private data class SuggestedPrompt(val titleAr: String, val titleEn: String, val queryAr: String, val queryEn: String)

private val islamicSuggestedPrompts = listOf(
    SuggestedPrompt(
        "تفسير سورة الفاتحة",
        "Explain Surah Al-Fatiha",
        "اشرح لي معاني سورة الفاتحة باختصار وبأسلوب ميسر مع التفسير الموثق.",
        "Briefly explain the core meanings of Surah Al-Faatiha based on classical Tafsir."
    ),
    SuggestedPrompt(
        "خطوات الوضوء والصلاة",
        "Wudu & Salah steps",
        "اشرح لي أركان وسنن الوضوء والصلاة خطوة بخطوة.",
        "Explain the obligatory steps and Sunnah of Wudu and Salah clearly."
    ),
    SuggestedPrompt(
        "خطة حفظ قرآنية ٣٠ يوماً",
        "30-day Quran plan",
        "ضع لي خطة عملية لحفظ جزء عمّ خلال ٣٠ يوماً مع وقت للمراجعة اليومية.",
        "Create a realistic 30-day memorization and review schedule for Juz Amma."
    ),
    SuggestedPrompt(
        "معنى أذكار الصباح",
        "Morning Adhkar meaning",
        "ما فضل ومعنى سيد الاستغفار وأذكار الصباح؟",
        "What is the meaning and virtue of Sayyid al-Istighfar and morning Adhkar?"
    )
)

@Composable
fun NoorixAiScreen(
    preferences: UserPreferences,
    isOnline: Boolean,
    messages: List<AiChatMessage>,
    streamingText: String,
    isLoading: Boolean,
    errorMessage: String?,
    remainingQuota: Int,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
    onSpeakText: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isAr = preferences.language == AppLanguage.ARABIC
    var promptInput by remember { mutableStateOf("") }
    var voiceNotice by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                promptInput = spoken.take(SecurityGuard.MAX_AI_PROMPT_LENGTH)
                voiceNotice = null
            }
        }
    }

    val launchSpeechInput: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isAr) "ar-SA" else "en-US")
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (isAr) "تحدث بسؤالك الإسلامي..." else "Speak your Islamic question..."
            )
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            voiceNotice = if (isAr) {
                "خدمة الإدخال الصوتي غير متوفرة على هذا الجهاز حالياً. يمكنك الكتابة مباشرة."
            } else {
                "Voice input service is not available on this device. You can type your question directly."
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchSpeechInput()
        } else {
            voiceNotice = if (isAr) {
                "يرجى منح إذن الميكروفون لاستخدام الإدخال الصوتي."
            } else {
                "Please allow microphone permission to use voice input."
            }
        }
    }

    LaunchedEffect(messages.size, streamingText) {
        if (messages.isNotEmpty() || streamingText.isNotEmpty()) {
            val targetIdx = (messages.size + if (streamingText.isNotEmpty()) 1 else 0).coerceAtLeast(0)
            if (targetIdx > 0) listState.animateScrollToItem(targetIdx - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Top Bar
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Noorix AI",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isAr) {
                                "مساعد إسلامي ذكي • الحصة المتبقية: $remainingQuota/د"
                            } else {
                                "Islamic Assistant • Remaining quota: $remainingQuota/min"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onClearChat,
                    enabled = messages.isNotEmpty() && !isLoading,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = if (isAr) "مسح المحادثة" else "Clear Chat",
                        tint = if (messages.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Authentic accuracy & AI guardrail notice
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) {
                            "الشرح مولّد بالذكاء الاصطناعي ولا يُعدّ فتوى شرعية. تحقّق دائماً من النصوص في قسم القرآن والأذكار."
                        } else {
                            "AI responses provide educational guidance only and are not formal fatwas. Verify scriptural text in the Quran & Adhkar sections."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!isOnline) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_offline_banner")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) {
                            "Noorix AI غير متصل حالياً — يلزم اتصال بالإنترنت لإرسال أسئلة جديدة."
                        } else {
                            "Noorix AI is offline — an internet connection is required for new responses."
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        AnimatedVisibility(visible = errorMessage != null || voiceNotice != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = errorMessage ?: voiceNotice.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        onDismissError()
                        voiceNotice = null
                    }) {
                        Text(if (isAr) "إغلاق" else "Dismiss")
                    }
                }
            }
        }

        // Suggested Prompts
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(islamicSuggestedPrompts) { suggestion ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = !isLoading) {
                            val q = if (isAr) suggestion.queryAr else suggestion.queryEn
                            onSendMessage(q)
                        }
                ) {
                    Text(
                        text = if (isAr) suggestion.titleAr else suggestion.titleEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Messages Area
        Box(modifier = Modifier.weight(1f)) {
            if (messages.isEmpty() && streamingText.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = if (isAr) "السلام عليكم! أنا Noorix AI" else "As-Salamu Alaykum! I am Noorix AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isAr) {
                                "يمكنني مساعدتك في فهم الآيات، شرح الصلاة والوضوء، معاني الأذكار اليومية، أو إعداد جدول لحفظ القرآن الكريم."
                            } else {
                                "Ask me about Quranic verse explanations, Wudu & Salah guidance, daily Adhkar meanings, or building a Quran memorization plan."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        AiChatBubble(
                            message = msg,
                            isAr = isAr,
                            onSpeak = {
                                onSpeakText(
                                    "Noorix AI",
                                    msg.text.take(450),
                                    if (isAr) "Arabic" else "English"
                                )
                            }
                        )
                    }
                    if (streamingText.isNotEmpty() || isLoading) {
                        item {
                            AiChatBubble(
                                message = AiChatMessage(
                                    id = "streaming",
                                    role = AiRole.ASSISTANT,
                                    text = streamingText.ifBlank {
                                        if (isAr) "جاري التفكير وكتابة الإجابة..." else "Thinking and preparing answer..."
                                    },
                                    timestampMillis = System.currentTimeMillis(),
                                    hasVerifiedSourceNote = false
                                ),
                                isAr = isAr,
                                isStreaming = true,
                                onSpeak = {}
                            )
                        }
                    }
                }
            }
        }

        // Composer
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) launchSpeechInput()
                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                        .testTag("ai_voice_input_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = if (isAr) "إدخال صوتي" else "Voice Input",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { if (it.length <= SecurityGuard.MAX_AI_PROMPT_LENGTH) promptInput = it },
                    placeholder = {
                        Text(
                            text = if (isAr) "اكتب سؤالك هنا..." else "Ask an Islamic question...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input"),
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    )
                )

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = {
                        val toSend = promptInput.trim()
                        if (toSend.isNotEmpty() && !isLoading) {
                            promptInput = ""
                            onSendMessage(toSend)
                        }
                    },
                    enabled = promptInput.isNotBlank() && !isLoading,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (promptInput.isNotBlank() && !isLoading) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .testTag("ai_send_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = if (isAr) "إرسال" else "Send",
                            tint = if (promptInput.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiChatBubble(
    message: AiChatMessage,
    isAr: Boolean,
    isStreaming: Boolean = false,
    onSpeak: () -> Unit
) {
    val isUser = message.role == AiRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
            },
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(0.90f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                )
                if (!isUser && !isStreaming) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "شرح ذكاء اصطناعي • تحقق من المصادر" else "AI Explanation • Verify sources",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IconButton(onClick = onSpeak, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = if (isAr) "استماع" else "Listen",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
