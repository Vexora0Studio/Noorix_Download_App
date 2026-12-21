package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.NoorixAiAssistant
import com.example.data.cloud.V7SavedAiConversation
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiChatSession
import com.example.data.repository.AiResponseMode
import com.example.data.repository.AiRole
import com.example.data.repository.AiTelemetryState
import com.example.security.SecurityGuard
import com.example.ui.components.GlassCard
import kotlinx.coroutines.launch

private data class SuggestedPrompt(val titleAr: String, val titleEn: String, val queryAr: String, val queryEn: String)

private val aiSuggestedPrompts = listOf(
    SuggestedPrompt(
        "تفسير سورة الفاتحة",
        "Explain Surah Al-Fatiha",
        "اشرح لي معاني سورة الفاتحة باختصار وبأسلوب ميسر مع التفسير الموثق.",
        "Explain the core meanings of Surah Al-Faatiha based on classical Tafsir."
    ),
    SuggestedPrompt(
        "خطة حفظ قرآنية",
        "30-day Quran plan",
        "ضع لي خطة عملية لحفظ جزء عمّ خلال ٣٠ يوماً مع وقت للمراجعة اليومية.",
        "Create a practical 30-day memorization and review schedule for Juz Amma."
    ),
    SuggestedPrompt(
        "أركان الوضوء والصلاة",
        "Wudu & Salah guide",
        "اشرح لي أركان وسنن الوضوء والصلاة خطوة بخطوة.",
        "Explain the obligatory steps and Sunnah of Wudu and Salah clearly."
    ),
    SuggestedPrompt(
        "اختبار إسلامي تفاعلي",
        "Islamic Quiz",
        "اسألني اختباراً تفاعلياً من ٣ أسئلة في السيرة النبوية والقرآن الكريم ثم قيّم إجابتي.",
        "Quiz me with 3 thoughtful questions on Seerah and Quran knowledge, waiting for my answers."
    ),
    SuggestedPrompt(
        "مفردات عربية قرآنية",
        "Quranic Vocabulary",
        "علّمني ٥ مفردات قرآنية مهمة اليوم مع معناها الدقيق وسياقها في الآيات.",
        "Teach me 5 essential Quranic Arabic vocabulary words today with exact roots and usage."
    ),
    SuggestedPrompt(
        "سؤال تعليمي / تقني",
        "Study & Tech help",
        "كيف أنظم جدول مذاكرة فعال للبرمجة والعلوم مع أوقات الصلاة؟",
        "How can I build an effective daily study and coding schedule balanced around prayer times?"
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
    sessions: List<AiChatSession> = emptyList(),
    activeSessionId: String = "",
    responseMode: AiResponseMode = AiResponseMode.AUTO,
    selectedModel: String = NoorixAiAssistant.DEFAULT_MODEL,
    aiTelemetry: AiTelemetryState = AiTelemetryState(),
    savedCloudConversations: List<V7SavedAiConversation> = emptyList(),
    isSignedIn: Boolean = false,
    onNewSession: () -> Unit = {},
    onSelectSession: (String) -> Unit = {},
    onDeleteSession: (String) -> Unit = {},
    onRenameSession: (String, String) -> Unit = { _, _ -> },
    onSaveSessionToCloud: (String) -> Unit = {},
    onDeleteCloudConversation: (String) -> Unit = {},
    onSelectResponseMode: (AiResponseMode) -> Unit = {},
    onSelectModel: (String) -> Unit = {},
    onSendMessage: (String, Bitmap?) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
    onSpeakText: (String, String, String) -> Unit,
    onBack: () -> Unit,
    showBackButton: Boolean = true
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val isAr = preferences.language == AppLanguage.ARABIC
    var promptInput by remember { mutableStateOf("") }
    var voiceNotice by remember { mutableStateOf<String?>(null) }
    var copiedNotice by remember { mutableStateOf(false) }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showSessionsDialog by remember { mutableStateOf(false) }
    var renameTargetSession by remember { mutableStateOf<AiChatSession?>(null) }
    var searchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = NoorixAiAssistant.decodeAndDownscaleBitmap(context, uri)
                if (decoded != null) {
                    attachedBitmap = decoded
                    voiceNotice = null
                } else {
                    voiceNotice = if (isAr) {
                        "تعذر قراءة الصورة المختارة. جرّب صورة أخرى."
                    } else {
                        "Could not read the selected image. Try another photo."
                    }
                }
            }
        }
    }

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
                if (isAr) "تحدث بسؤالك..." else "Speak your question..."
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

    if (showSessionsDialog) {
        AlertDialog(
            onDismissRequest = { showSessionsDialog = false },
            title = {
                Text(
                    if (isAr) "المحادثات (${sessions.size}) • السحابة (${savedCloudConversations.size})"
                    else "Chats (${sessions.size}) • Cloud (${savedCloudConversations.size})"
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(300.dp)
                ) {
                    if (sessions.isEmpty() && savedCloudConversations.isEmpty()) {
                        item {
                            Text(if (isAr) "لا توجد محادثات محفوظة بعد." else "No saved conversations yet.")
                        }
                    }
                    items(sessions, key = { it.id }) { session ->
                        val isActive = session.id == activeSessionId
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSession(session.id)
                                    showSessionsDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isAr) "${session.messages.size} رسالة • محلي" else "${session.messages.size} messages • Local",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSignedIn && session.messages.isNotEmpty()) {
                                    IconButton(onClick = { onSaveSessionToCloud(session.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.BookmarkAdd,
                                            contentDescription = if (isAr) "حفظ في السحابة" else "Save to Cloud",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(onClick = { renameTargetSession = session }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = if (isAr) "إعادة التسمية" else "Rename Session",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onDeleteSession(session.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = if (isAr) "حذف المحادثة" else "Delete Session",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                    if (savedCloudConversations.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isAr) "المحادثات المحفوظة سحابياً" else "Cloud Saved Favorites",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(savedCloudConversations, key = { "cloud_${it.id}" }) { cloudConv ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudDone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cloudConv.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = cloudConv.modelUsed,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteCloudConversation(cloudConv.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = if (isAr) "حذف من السحابة" else "Delete Cloud Chat",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSessionsDialog = false }) {
                    Text(if (isAr) "إغلاق" else "Close")
                }
            }
        )
    }

    renameTargetSession?.let { target ->
        AiRenameSessionDialog(
            isAr = isAr,
            initialTitle = target.title,
            onDismiss = { renameTargetSession = null },
            onConfirm = { newTitle ->
                onRenameSession(target.id, newTitle)
                renameTargetSession = null
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Top Bar + Session & Mode Controls
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    if (showBackButton) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isAr) "رجوع" else "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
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
                        val modelDisplay = when (selectedModel) {
                            NoorixAiAssistant.FAST_LITE_MODEL -> "Gemini 3.5 Lite"
                            NoorixAiAssistant.FALLBACK_FLASH_MODEL -> "Gemini 3.8 Flash"
                            else -> "Gemini 4 Hydrogen"
                        }
                        Text(
                            text = if (isAr) {
                                "$modelDisplay • الحصة المتبقية: $remainingQuota/د"
                            } else {
                                "$modelDisplay • Quota: $remainingQuota/min"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSignedIn && messages.isNotEmpty()) {
                        IconButton(
                            onClick = { onSaveSessionToCloud(activeSessionId) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ai_save_cloud_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = if (isAr) "حفظ في السحابة" else "Save to Cloud",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = { showSessionsDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_sessions_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = if (isAr) "المحادثات المحفوظة" else "Saved Chats",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = {
                            attachedBitmap = null
                            promptInput = ""
                            onNewSession()
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_new_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddComment,
                            contentDescription = if (isAr) "محادثة جديدة" else "New Chat",
                            tint = MaterialTheme.colorScheme.primary
                        )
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
            }

            Spacer(modifier = Modifier.height(6.dp))

            AiV4ModelAndTelemetryBar(
                isAr = isAr,
                selectedModel = selectedModel,
                telemetry = aiTelemetry,
                searchActive = searchActive,
                onToggleSearch = {
                    searchActive = !searchActive
                    if (!searchActive) searchQuery = ""
                },
                onSelectModel = onSelectModel
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Response Mode Chips (Auto / Concise / Detailed)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(AiResponseMode.entries) { mode ->
                    FilterChip(
                        selected = responseMode == mode,
                        onClick = { onSelectResponseMode(mode) },
                        label = {
                            Text(
                                text = if (isAr) mode.titleAr else mode.titleEn,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("ai_mode_${mode.name}")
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
                            "مساعد شامل للمعرفة العامة والدينية والتعليمية والتقنية • تحقّق دائماً من النصوص في المصحف ولا يُعدّ فتوى شرعية."
                        } else {
                            "Handles general, Islamic, educational & technical queries • Verify Quran text directly; not a formal fatwa."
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

        AnimatedVisibility(visible = copiedNotice) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF10B981).copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "تم نسخ الإجابة إلى الحافظة." else "Answer copied to clipboard.",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF047857)
                    )
                    TextButton(onClick = { copiedNotice = false }) {
                        Text(if (isAr) "حسناً" else "OK")
                    }
                }
            }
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
            items(aiSuggestedPrompts) { suggestion ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = !isLoading) {
                            val q = if (isAr) suggestion.queryAr else suggestion.queryEn
                            onSendMessage(q, null)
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

        AnimatedVisibility(visible = searchActive) {
            AiInChatSearchField(
                isAr = isAr,
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onCloseSearch = {
                    searchActive = false
                    searchQuery = ""
                }
            )
        }

        val displayedMessages = remember(messages, searchQuery) {
            val clean = searchQuery.trim().lowercase()
            if (clean.isBlank()) messages else messages.filter { it.text.lowercase().contains(clean) }
        }

        // Messages Area
        Box(modifier = Modifier.weight(1f)) {
            if (displayedMessages.isEmpty() && streamingText.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                if (isAr) "لا توجد نتائج مطابقة داخل المحادثة" else "No matching messages found"
                            } else {
                                if (isAr) "اسأل Noorix AI مباشرة" else "Ask Noorix AI Directly"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isAr) {
                                "اطرح سؤالاً دينياً أو علمياً أو تقنياً أو أرفق صورة لتحليلها، مع متابعة الأسئلة اللاحقة في نفس السياق."
                            } else {
                                "Ask Islamic, general, educational, or tech questions, attach an image to analyze, and follow up in multi-turn context."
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
                    items(displayedMessages, key = { it.id }) { msg ->
                        AiChatBubble(
                            message = msg,
                            isAr = isAr,
                            onSpeak = {
                                onSpeakText(
                                    "Noorix AI",
                                    msg.text.take(450),
                                    if (isAr) "Arabic" else "English"
                                )
                            },
                            onCopy = {
                                clipboard.setText(AnnotatedString(msg.text))
                                copiedNotice = true
                            },
                            onShare = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, msg.text)
                                }
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(
                                            sendIntent,
                                            if (isAr) "مشاركة إجابة Noorix AI" else "Share Noorix AI Answer"
                                        )
                                    )
                                }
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
                                        if (isAr) "جاري المعالجة..." else "Thinking..."
                                    },
                                    timestampMillis = System.currentTimeMillis(),
                                    hasVerifiedSourceNote = false
                                ),
                                isAr = isAr,
                                isStreaming = true,
                                onSpeak = {},
                                onCopy = {},
                                onShare = {}
                            )
                        }
                    }
                }
            }
        }

        // Attached Photo Preview Chip
        attachedBitmap?.let { bmp ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .testTag("ai_attached_image_chip")
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = if (isAr) "صورة مرفقة" else "Attached image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "صورة مرفقة جاهزة للتحليل" else "Image attached for Gemini analysis",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = { attachedBitmap = null }) {
                        Icon(Icons.Default.Close, contentDescription = if (isAr) "إزالة الصورة" else "Remove image")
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
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f))
                        .testTag("ai_attach_image_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = if (isAr) "إرفاق صورة" else "Attach Photo",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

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

                Spacer(modifier = Modifier.width(4.dp))

                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { if (it.length <= SecurityGuard.MAX_AI_PROMPT_LENGTH) promptInput = it },
                    placeholder = {
                        Text(
                            text = if (isAr) "اكتب سؤالك هنا..." else "Ask anything...",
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

                Spacer(modifier = Modifier.width(4.dp))

                val canSend = (promptInput.isNotBlank() || attachedBitmap != null) && !isLoading
                IconButton(
                    onClick = {
                        val toSend = promptInput.trim()
                        val imageToSend = attachedBitmap
                        if ((toSend.isNotEmpty() || imageToSend != null) && !isLoading) {
                            promptInput = ""
                            attachedBitmap = null
                            onSendMessage(toSend, imageToSend)
                        }
                    },
                    enabled = canSend,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) {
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
                            tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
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
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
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
                if (isUser && message.hasImageAttachment) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAr) "صورة مرفقة" else "Photo attached",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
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
                            text = if (isAr) "Noorix AI • تحقّق من المصادر" else "Noorix AI • Verify sources",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onCopy,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("ai_copy_btn_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = if (isAr) "نسخ الإجابة" else "Copy Answer",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onShare,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("ai_share_btn_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = if (isAr) "مشاركة" else "Share Answer",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onSpeak,
                                modifier = Modifier.size(40.dp)
                            ) {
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
}
