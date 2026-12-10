package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.auth.NoorixAuthState
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.SmartNotificationSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter

@Composable
fun UserProfileScreen(
    preferences: UserPreferences,
    authState: NoorixAuthState,
    isAdminVerified: Boolean,
    khatmahPercent: Int,
    totalXp: Int,
    streakDays: Int,
    certificatesCount: Int,
    statusMessage: String?,
    onSignIn: (Context) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onExportBackupJson: () -> String,
    onDeleteAllAccountAndLocalData: () -> Unit,
    onClearStatus: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var backupPreview by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("profile_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isAr) "رجوع" else "Back"
                    )
                }
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isAr) "الملف الشخصي والمزامنة" else "Profile & Cloud Sync",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (statusMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onClearStatus) {
                            Text(if (isAr) "تم" else "OK")
                        }
                    }
                }
            }
        }

        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ) {
                if (authState.isSignedIn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = authState.displayName.ifBlank { if (isAr) "مستخدم نوريكس" else "Noorix User" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = authState.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSyncNow,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_sync_button")
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAr) "مزامنة الآن" else "Sync Now")
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_signout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAr) "خروج" else "Sign Out")
                        }
                    }
                    if (isAdminVerified) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenAdminPanel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_open_admin_button")
                        ) {
                            Text(if (isAr) "فتح لوحة إدارة V4" else "Open Admin Control Panel V4")
                        }
                    }
                } else {
                    Text(
                        text = if (isAr) "التصفح المحلي مفعّل بدون حساب" else "Guest Local Mode Active",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isAr) {
                            "تسجيل الدخول عبر Google اختياري لحفظ تقدمك السحابي والمشاركة في المجتمع."
                        } else {
                            "Google Sign-In is optional to back up progress to the cloud and join Community."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!authState.errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = authState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onSignIn(context) },
                        enabled = !authState.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_signin_button")
                    ) {
                        Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (authState.isLoading) {
                                if (isAr) "جارٍ التحقق..." else "Signing in..."
                            } else {
                                if (isAr) "تسجيل الدخول عبر Google" else "Sign in with Google"
                            }
                        )
                    }
                }
            }
        }

        item {
            GlassCard {
                Text(
                    text = if (isAr) "ملخص إنجازاتك الروحية" else "Your Progress Summary",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBadge(if (isAr) "الختمة" else "Khatmah", "$khatmahPercent%")
                    StatBadge("XP", "$totalXp")
                    StatBadge(if (isAr) "السلسلة" else "Streak", "${streakDays}d")
                    StatBadge(if (isAr) "الشهادات" else "Certs", "$certificatesCount")
                }
            }
        }

        item {
            GlassCard {
                Text(
                    text = if (isAr) "النسخ الاحتياطي والتصدير (JSON)" else "Export Local Backup (JSON)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) {
                        "صدّر جميع سجلات الصلوات والصدقات والمكتبة والأكاديمية كملف نصي منسق."
                    } else {
                        "Export your prayer check-ins, Sadaqah log, Library, and Academy progress."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { backupPreview = onExportBackupJson() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_export_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isAr) "توليد نسخة احتياطية" else "Generate JSON Backup")
                }

                backupPreview?.let { json ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = json.take(450) + if (json.length > 450) "\n..." else "",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { clipboard.setText(AnnotatedString(json)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAr) "نسخ" else "Copy")
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Noorix v4.0 Backup")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, null))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAr) "مشاركة" else "Share")
                        }
                    }
                }
            }
        }

        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            ) {
                Text(
                    text = if (isAr) "منطقة الخطر • حذف البيانات" else "Danger Zone • Data Deletion",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) {
                        "يحذف هذا الإجراء سجلاتك المحلية والسحابية وتاريخ المحادثات بشكل دائم."
                    } else {
                        "Permanently erase all local and cloud worship logs, settings, and AI history."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_clear_data_button")
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isAr) "حذف كافة بياناتي" else "Clear Local & Cloud Data")
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (isAr) "تأكيد حذف البيانات" else "Confirm Data Deletion") },
            text = {
                Text(
                    if (isAr) {
                        "هل أنت متأكد من حذف جميع البيانات المحلية والسحابية؟ لا يمكن التراجع عن هذا الإجراء."
                    } else {
                        "Are you sure you want to delete all local and cloud account data? This cannot be undone."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        backupPreview = null
                        onDeleteAllAccountAndLocalData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (isAr) "نعم، احذف الكل" else "Yes, Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun StatBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SmartNotificationsScreen(
    preferences: UserPreferences,
    settings: SmartNotificationSettings,
    onUpdateSettings: (SmartNotificationSettings) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("smart_notifications_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("smart_notif_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isAr) "رجوع" else "Back"
                    )
                }
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "مركز التنبيهات الذكية" else "Smart Notifications Center",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) {
                            "تحكم بالتنبيهات وساعات الهدوء (عدم الإزعاج)"
                        } else {
                            "Per-category alerts & Do-Not-Disturb quiet hours"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            GlassCard {
                NotificationToggleRow(
                    title = if (isAr) "تنبيهات الصلاة والأذان" else "Prayer & Adhan Alerts",
                    subtitle = if (isAr) "تذكير بمواقيت الصلوات الخمس" else "Alerts for the five daily prayers",
                    checked = settings.prayerEnabled,
                    testTag = "smart_notif_prayer_switch",
                    onCheckedChange = { onUpdateSettings(settings.copy(prayerEnabled = it)) }
                )
                NotificationToggleRow(
                    title = if (isAr) "تنبيهات الأذكار اليومية" else "Daily Adhkar Alerts",
                    subtitle = if (isAr) "أذكار الصباح والمساء" else "Morning and evening Adhkar",
                    checked = settings.adhkarEnabled,
                    testTag = "smart_notif_adhkar_switch",
                    onCheckedChange = { onUpdateSettings(settings.copy(adhkarEnabled = it)) }
                )
                NotificationToggleRow(
                    title = if (isAr) "تذكير الورد القرآني والمهام" else "Quran & Daily Tasks Reminder",
                    subtitle = if (isAr) "متابعة الحفظ والورد اليومي" else "Daily reading and task checklist",
                    checked = settings.quranReminderEnabled,
                    testTag = "smart_notif_quran_switch",
                    onCheckedChange = { onUpdateSettings(settings.copy(quranReminderEnabled = it)) }
                )
                NotificationToggleRow(
                    title = if (isAr) "تذكير صيام الإثنين والخميس والبيض" else "Voluntary Fasting Reminder",
                    subtitle = if (isAr) "تنبيهات الأيام المباركة للصيام" else "Monday/Thursday & Ayyam al-Bid",
                    checked = settings.fastingReminderEnabled,
                    testTag = "smart_notif_fasting_switch",
                    onCheckedChange = { onUpdateSettings(settings.copy(fastingReminderEnabled = it)) }
                )
                NotificationToggleRow(
                    title = if (isAr) "تنبيهات المواسم والمناسبات الهجرية" else "Hijri Events & Ramadan Alerts",
                    subtitle = if (isAr) "رمضان والعشر الأواخر والأعياد" else "Ramadan, Eid, and sacred nights",
                    checked = settings.eventsReminderEnabled,
                    testTag = "smart_notif_events_switch",
                    onCheckedChange = { onUpdateSettings(settings.copy(eventsReminderEnabled = it)) }
                )
            }
        }

        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DoNotDisturbOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isAr) "وضع عدم الإزعاج (ساعات الهدوء)" else "Do Not Disturb (Quiet Hours)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "يؤجل التنبيهات غير الحرجة بين ${settings.dndStartHour}:00 و ${settings.dndEndHour}:00"
                                } else {
                                    "Suppresses non-urgent alerts between ${settings.dndStartHour}:00 and ${settings.dndEndHour}:00"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = settings.dndEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(dndEnabled = it)) },
                        modifier = Modifier.testTag("smart_notif_dnd_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HourStepper(
                        label = if (isAr) "بداية الهدوء" else "Start Hour",
                        hour = settings.dndStartHour,
                        onChange = { next -> onUpdateSettings(settings.copy(dndStartHour = next)) }
                    )
                    HourStepper(
                        label = if (isAr) "نهاية الهدوء" else "End Hour",
                        hour = settings.dndEndHour,
                        onChange = { next -> onUpdateSettings(settings.copy(dndEndHour = next)) }
                    )
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun HourStepper(
    label: String,
    hour: Int,
    onChange: (Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = { onChange((hour + 23) % 24) },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) { Text("-") }
            Text(
                text = String.format("%02d:00", hour),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            OutlinedButton(
                onClick = { onChange((hour + 1) % 24) },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) { Text("+") }
        }
    }
}
