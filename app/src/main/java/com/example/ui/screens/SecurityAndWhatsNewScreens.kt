package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.PrivacySettingsState
import com.example.ui.components.GlassCard

@Composable
fun SecurityPrivacyScreen(
    preferences: UserPreferences,
    privacySettings: PrivacySettingsState,
    privateRecordingsCount: Int,
    aiHistoryCount: Int,
    onToggleSaveAiHistory: (Boolean) -> Unit,
    onToggleLocalRecording: (Boolean) -> Unit,
    onClearAiChat: () -> Unit,
    onDeleteAllRecordings: () -> Int,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val isAr = preferences.language == AppLanguage.ARABIC
    var feedbackMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = if (isAr) "الأمان والخصوصية" else "Security & Privacy",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "NOORIX v${BuildConfig.VERSION_NAME} • Vexora Studio",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (feedbackMsg != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF10B981).copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedbackMsg.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF047857),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            GlassCard {
                Text(
                    text = if (isAr) "عناصر التحكم بالخصوصية" else "Privacy Controls",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "حفظ سجل محادثات Noorix AI محلياً" else "Save Noorix AI chat history locally",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "$aiHistoryCount رسالة محفوظة في مساحة التطبيق الخاصة" else "$aiHistoryCount messages in app-private storage",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = privacySettings.saveAiChatHistory,
                        onCheckedChange = onToggleSaveAiHistory
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "السماح بتسجيل تلاوتي محلياً" else "Allow local private voice recordings",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "$privateRecordingsCount تسجيل محفوظ على جهازك فقط" else "$privateRecordingsCount private recordings on device",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = privacySettings.allowVoiceRecordingLocally,
                        onCheckedChange = onToggleLocalRecording
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onClearAiChat()
                            feedbackMsg = if (isAr) "تم مسح سجل محادثات Noorix AI بالكامل." else "Noorix AI chat history cleared."
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isAr) "مسح المحادثات" else "Clear Chat")
                    }
                    Button(
                        onClick = {
                            val deleted = onDeleteAllRecordings()
                            feedbackMsg = if (isAr) "تم حذف $deleted تسجيل صوتي خاص." else "Deleted $deleted private recordings."
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("security_delete_recordings_btn")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "حذف التسجيلات" else "Delete Audio")
                    }
                }
            }
        }

        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "حماية NOORIX v2.0 المنفّذة فعلياً" else "Implemented Security Safeguards",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                val itemsList = if (isAr) listOf(
                    "توثيق طلبات الذكاء الاصطناعي عبر Firebase App Check بدون أي مفاتيح API مكشوفة في التطبيق.",
                    "فحص وتنظيف جميع مدخلات المستخدم وحظر وسوم HTML/XSS والأنماط الخطرة قبل الإرسال.",
                    "تحديد معدل الطلبات (Rate Limiting) بحد أقصى ١٠ طلبات في الدقيقة لحماية الخدمة.",
                    "عزل التسجيلات الصوتية وبيانات المهام والحفظ داخل مجلد التطبيق الخاص (MODE_PRIVATE).",
                    "التحقق الصارم من روابط HTTPS ومستودعات التحميل المسموح بها فقط."
                ) else listOf(
                    "Firebase App Check attestation on AI requests with zero hardcoded client API keys.",
                    "Input validation blocking HTML/XSS and SQL-like payloads across AI prompts and custom tasks.",
                    "Sliding-window rate limiter (max 10 AI prompts/minute).",
                    "Private voice recordings & user progress confined to app-private filesDir.",
                    "Strict HTTPS & GitHub host allowlisting for APK downloads."
                )
                itemsList.forEach { bullet ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF059669),
                            modifier = Modifier.size(16.dp).padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(bullet, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "شفافية وحدود الأمان الواقعية" else "Security Transparency & Realistic Limits",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isAr) {
                        "لا يوجد تطبيق غير قابل للاختراق بنسبة ١٠٠٪. تُرسل أسئلة Noorix AI إلى خدمة Google Gemini السحابية عند توفر الإنترنت للمعالجة، بينما يعمل القرآن والمواقيت والأذكار والتسجيلات محلياً. تجنّب كتابة معلومات شخصية أو بنكية حساسة داخل المحادثة، وثبّت التطبيق من صفحة Vexora Studio الرسمية فقط."
                    } else {
                        "No application can guarantee 100% invulnerability. Noorix AI queries are sent over TLS to Google/Firebase AI servers when online, while Quran, prayer times, tasks, and recordings remain local. Avoid entering personal sensitive secrets in prompts, and install updates only from official Vexora Studio releases."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun WhatsNewV2Screen(
    preferences: UserPreferences,
    onOpenAi: () -> Unit,
    onOpenDailyTasks: () -> Unit,
    onOpenMemorization: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenApkDownload: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = if (isAr) "الجديد في NOORIX v2.0" else "What's New in NOORIX v2.0",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "ترقية كبرى من استوديو فيكسورا • Vexora Studio" else "Major Upgrade by Vexora Studio",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        val entries = listOf(
            WhatsNewFeatureRow(
                icon = Icons.Rounded.AutoAwesome,
                titleAr = "١. مساعد Noorix AI الإسلامي",
                titleEn = "1. Noorix AI Islamic Assistant",
                descAr = "إجابات مباشرة عبر Firebase AI Logic لشرح القرآن والوضوء والصلاة والأذكار وخطط الحفظ مع الإدخال الصوتي وسجل المحادثات.",
                descEn = "Powered by Firebase AI Logic with streaming answers, suggested Islamic questions, voice input, and persistent history.",
                onClick = onOpenAi
            ),
            WhatsNewFeatureRow(
                icon = Icons.Default.TaskAlt,
                titleAr = "٢. المهام الإسلامية اليومية",
                titleEn = "2. Islamic Daily Tasks",
                descAr = "قائمة العبادات اليومية مع مهام مخصصة وإحصائيات أسبوعية وشهرية وسلاسل الالتزام والتذكيرات.",
                descEn = "Preloaded Islamic daily checklist, custom worship tasks, weekly/monthly analytics, streaks & daily reminders.",
                onClick = onOpenDailyTasks
            ),
            WhatsNewFeatureRow(
                icon = Icons.Default.Lock,
                titleAr = "٣. حفظ القرآن والتسميع الصوتي",
                titleEn = "3. Quran Memorization & Recitation",
                descAr = "إخفاء كلمات القرآن بـ ٣ مستويات صعوبة + تسجيل تلاوتك محلياً بخصوصية تامة مع مطابقة الكلمات.",
                descEn = "Hide Quran words across 3 difficulty levels plus private local voice recording & Arabic word matching.",
                onClick = onOpenMemorization
            ),
            WhatsNewFeatureRow(
                icon = Icons.Default.Extension,
                titleAr = "٤. ألعاب القرآن التعليمية ثنائية الأبعاد",
                titleEn = "4. Quran 2D Educational Games",
                descAr = "٥ ألعاب تعليمية أوفلاين (أكمل الآية، رتّب الكلمات، اختبار السور، تحدي الحفظ، معرفة القرآن) والتحدي اليومي.",
                descEn = "5 offline 2D educational games using verified Quran text & facts plus Daily Challenge mode.",
                onClick = onOpenGames
            ),
            WhatsNewFeatureRow(
                icon = Icons.Default.Security,
                titleAr = "٥. الحماية والخصوصية الشاملة",
                titleEn = "5. Complete Security & Privacy",
                descAr = "تنظيف المدخلات، تحديد معدل الطلبات، شاشة الأمان والخصوصية، وتأمين صفحة الويب الرسمية بسياسات CSP.",
                descEn = "Input validation, rate limiting, dedicated Security & Privacy controls, and hardened GitHub Pages CSP.",
                onClick = onOpenSecurity
            )
        )

        items(entries.size) { index ->
            val item = entries[index]
            GlassCard(onClick = item.onClick) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) item.titleAr else item.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) item.descAr else item.descEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (isAr) "فتح" else "Open",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Button(
                onClick = onOpenApkDownload,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Android, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isAr) "صفحة تحميل APK الرسمية" else "Official APK Download Center")
            }
        }
    }
}

private data class WhatsNewFeatureRow(
    val icon: ImageVector,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val onClick: () -> Unit
)
