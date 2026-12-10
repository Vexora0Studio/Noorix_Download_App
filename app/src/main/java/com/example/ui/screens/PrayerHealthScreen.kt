package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.notifications.DiagnosticCheckStatus
import com.example.notifications.PrayerHealthReport
import com.example.notifications.ServiceAdhanState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrayerHealthScreen(
    preferences: UserPreferences,
    report: PrayerHealthReport,
    serviceAdhanState: ServiceAdhanState,
    onRunFullDiagnostic: () -> Unit,
    onSendInstantTestNotification: () -> Unit,
    onTestBackgroundAdhanService: () -> Unit,
    onStopBackgroundAdhan: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isAr = preferences.language == AppLanguage.ARABIC
    val checkedTimeText = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).format(Date(report.checkedAtMillis))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("prayer_health_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header & Summary
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("prayer_health_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "فحص صحة الأذان (PRAYER HEALTH)" else "NOORIX PRAYER HEALTH",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "فحص فعلي للأذونات، المنبهات، ملفات الصوت، والبطارية • $checkedTimeText"
                            } else {
                                "Live diagnostics for alarms, permissions, audio & battery • $checkedTimeText"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = null,
                        tint = Color(0xFF059669),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HealthMetricPill(
                        label = if (isAr) "سليم: ${report.passCount}" else "Pass: ${report.passCount}",
                        color = Color(0xFF059669),
                        modifier = Modifier.weight(1f)
                    )
                    HealthMetricPill(
                        label = if (isAr) "تنبيه: ${report.warningCount}" else "Warn: ${report.warningCount}",
                        color = Color(0xFFD97706),
                        modifier = Modifier.weight(1f)
                    )
                    HealthMetricPill(
                        label = if (isAr) "عطل: ${report.failCount}" else "Fail: ${report.failCount}",
                        color = Color(0xFFDC2626),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRunFullDiagnostic,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("diag_run_full_test_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "تشغيل الفحص الشامل الآن" else "RUN FULL DIAGNOSTIC TEST")
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSendInstantTestNotification,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("diag_test_notification_button")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "إشعار فوري" else "Test Notify")
                    }

                    if (serviceAdhanState.isActive) {
                        Button(
                            onClick = onStopBackgroundAdhan,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("diag_stop_fgs_button")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "إيقاف الخدمة" else "Stop Service")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onTestBackgroundAdhanService,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("diag_test_fgs_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "اختبار الأذان بالخلفية" else "Test FGS Audio")
                        }
                    }
                }
            }
        }

        // Individual Diagnostic Checks
        items(report.items, key = { it.key }) { item ->
            val (badgeColor, badgeIcon, badgeText) = when (item.status) {
                DiagnosticCheckStatus.PASS -> Triple(
                    Color(0xFF059669),
                    Icons.Default.CheckCircle,
                    if (isAr) "ناجح" else "PASS"
                )
                DiagnosticCheckStatus.WARNING -> Triple(
                    Color(0xFFD97706),
                    Icons.Default.Warning,
                    if (isAr) "تحذير" else "WARNING"
                )
                DiagnosticCheckStatus.FAIL -> Triple(
                    Color(0xFFDC2626),
                    Icons.Default.Error,
                    if (isAr) "غير جاهز" else "FAIL"
                )
            }
            GlassCard(
                borderColor = badgeColor.copy(alpha = 0.45f),
                modifier = Modifier.testTag("diag_item_${item.key}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) item.titleAr else item.titleEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isAr) item.detailAr else item.detailEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Android 12-16 & Infinix XOS OEM Battery Guidance Card
        item {
            GlassCard(modifier = Modifier.testTag("diag_oem_battery_card")) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BatteryChargingFull,
                        contentDescription = null,
                        tint = Color(0xFF0284C7)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "إعدادات أندرويد وأجهزة Infinix XOS" else "Android & Infinix XOS Reliability",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isAr) {
                        "• فعّل «الإشعارات» و«المنبهات الدقيقة».\n" +
                            "• في أندرويد 14+: فعّل إذن العرض بملء الشاشة لوضع الصلاة الاختياري.\n" +
                            "• في أجهزة Infinix XOS: افتح مدير الهاتف (Phone Master) ← إدارة التشغيل التلقائي ← فعّل Noorix، واضبط البطارية على «غير مقيد»."
                    } else {
                        "• Allow Notifications & Exact Alarms.\n" +
                            "• On Android 14+: enable Full-Screen Intent if you want Prayer Mode over lock screen.\n" +
                            "• On Infinix XOS: open Phone Master -> Auto-Start Management -> enable Noorix, and set App Battery to Unrestricted."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isAr) "فتح إعدادات إشعارات التطبيق" else "Open App Notification Settings")
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        OutlinedButton(
                            onClick = onRequestExactAlarmPermission,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isAr) "فتح إذن المنبهات الدقيقة" else "Open Exact Alarm Permission")
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        OutlinedButton(
                            onClick = {
                                try {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isAr) "فتح إذن شاشة وضع الصلاة (Android 14+)" else "Open Full-Screen Intent Settings")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isAr) "تفاصيل التطبيق والبطارية (غير مقيد)" else "App Info & Battery Settings")
                    }
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun HealthMetricPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
