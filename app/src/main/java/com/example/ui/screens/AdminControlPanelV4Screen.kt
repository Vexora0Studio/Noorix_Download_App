package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.NoorixAiAssistant
import com.example.data.cloud.CloudAiConfig
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.viewmodel.AdminDashboardUiState

private enum class AdminSection(val titleAr: String, val titleEn: String) {
    OVERVIEW("نظرة عامة", "Overview"),
    USERS("المستخدمون", "Users"),
    AI_CONFIG("إعدادات AI", "AI & Config"),
    RELEASES("الإصدارات", "Releases"),
    MODERATION("البلاغات والمنشورات", "Moderation"),
    AUDIT("سجل التدقيق", "Audit Logs")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminControlPanelV4Screen(
    preferences: UserPreferences,
    isAdminVerified: Boolean,
    adminState: AdminDashboardUiState,
    cloudAiConfig: CloudAiConfig,
    onRefresh: () -> Unit,
    onToggleUserBan: (uid: String, currentRole: String, nextBanned: Boolean) -> Unit,
    onSetUserRole: (uid: String, nextRole: String, banned: Boolean) -> Unit,
    onSaveAiConfig: (CloudAiConfig) -> Unit,
    onPublishRelease: (
        versionName: String,
        versionCode: Int,
        titleAr: String,
        titleEn: String,
        notesAr: String,
        notesEn: String,
        downloadUrl: String,
        isMandatory: Boolean
    ) -> Unit,
    onResolveReport: (reportId: String, targetPostId: String, hideTargetPost: Boolean, dismiss: Boolean) -> Unit,
    onSetPostStatus: (postId: String, status: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    var activeSection by remember { mutableStateOf(AdminSection.OVERVIEW) }

    var draftConfig by remember(cloudAiConfig) { mutableStateOf(cloudAiConfig) }
    var releaseVersionName by remember { mutableStateOf("7.0") }
    var releaseVersionCode by remember { mutableStateOf("9") }
    var releaseTitleAr by remember { mutableStateOf("") }
    var releaseTitleEn by remember { mutableStateOf("") }
    var releaseNotesAr by remember { mutableStateOf("") }
    var releaseNotesEn by remember { mutableStateOf("") }
    var releaseUrl by remember { mutableStateOf("https://github.com/vexora0studio/Noorix_Download_App/releases") }
    var releaseMandatory by remember { mutableStateOf(false) }

    LaunchedEffect(isAdminVerified) {
        if (isAdminVerified) {
            onRefresh()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_panel_v4_list"),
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
                    modifier = Modifier.testTag("admin_panel_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isAr) "رجوع" else "Back"
                    )
                }
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "لوحة تحكم المسؤول V7" else "Admin Control Panel V7",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) "حماية RBAC موثقة من قواعد Firestore" else "Server-enforced RBAC administration",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAdminVerified) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("admin_refresh_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = if (isAr) "تحديث" else "Refresh")
                    }
                }
            }
        }

        if (!isAdminVerified) {
            item {
                GlassCard(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) {
                                "وصول مقيّد: يجب تسجيل الدخول بحساب المسؤول الموثق للوصول إلى لوحة الإدارة."
                            } else {
                                "Access Restricted: Verified administrator Google account required."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        } else {
            adminState.statusMessage?.let { msg ->
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (adminState.isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdminSection.entries.forEach { sec ->
                        FilterChip(
                            selected = activeSection == sec,
                            onClick = { activeSection = sec },
                            label = { Text(if (isAr) sec.titleAr else sec.titleEn) }
                        )
                    }
                }
            }

            when (activeSection) {
                AdminSection.OVERVIEW -> {
                    item {
                        GlassCard {
                            Text(
                                text = if (isAr) "ملخص النظام المباشر" else "Live Ecosystem Metrics",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val pendingReports = adminState.reports.count { it.status == "pending" || it.status == "open" }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AdminMetricBox(if (isAr) "المستخدمون" else "Users", "${adminState.users.size}")
                                AdminMetricBox(if (isAr) "المنشورات" else "Posts", "${adminState.allPosts.size}")
                                AdminMetricBox(if (isAr) "بلاغات معلقة" else "Pending", "$pendingReports")
                                AdminMetricBox(if (isAr) "السجلات" else "Logs", "${adminState.auditLogs.size}")
                            }
                        }
                    }
                }

                AdminSection.USERS -> {
                    if (adminState.users.isEmpty()) {
                        item {
                            GlassCard {
                                Text(if (isAr) "لا يوجد مستخدمون مسجلون حالياً." else "No registered cloud users yet.")
                            }
                        }
                    } else {
                        items(adminState.users, key = { it.uid }) { user ->
                            GlassCard {
                                Text(
                                    text = "${user.displayName.ifBlank { "User" }} (${user.role})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${user.email} • Khatmah ${user.khatmahPct}% • XP ${user.totalXp}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onToggleUserBan(user.uid, user.role, !user.banned) }
                                    ) {
                                        Text(
                                            if (user.banned) {
                                                if (isAr) "فك الحظر" else "Unban"
                                            } else {
                                                if (isAr) "حظر" else "Ban"
                                            }
                                        )
                                    }
                                    val nextRole = if (user.role == "moderator") "user" else "moderator"
                                    OutlinedButton(
                                        onClick = { onSetUserRole(user.uid, nextRole, user.banned) }
                                    ) {
                                        Text(
                                            if (user.role == "moderator") {
                                                if (isAr) "إلغاء الإشراف" else "Demote User"
                                            } else {
                                                if (isAr) "ترقية لمشرف" else "Make Moderator"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.AI_CONFIG -> {
                    item {
                        GlassCard {
                            Text(
                                text = if (isAr) "إعدادات Noorix AI والمنصة" else "Noorix AI & Platform Controls",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    NoorixAiAssistant.DEFAULT_MODEL,
                                    NoorixAiAssistant.FALLBACK_FLASH_MODEL,
                                    NoorixAiAssistant.FAST_LITE_MODEL
                                ).forEach { m ->
                                    FilterChip(
                                        selected = draftConfig.defaultModel == m,
                                        onClick = { draftConfig = draftConfig.copy(defaultModel = m) },
                                        label = { Text(m) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (isAr) "تفعيل النشر في المجتمع" else "Enable Community Posting")
                                Switch(
                                    checked = draftConfig.communityEnabled,
                                    onCheckedChange = { draftConfig = draftConfig.copy(communityEnabled = it) }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (isAr) "إظهار قسم رمضان في الرئيسية" else "Show Ramadan Section on Home")
                                Switch(
                                    checked = draftConfig.ramadanSectionEnabled,
                                    onCheckedChange = { draftConfig = draftConfig.copy(ramadanSectionEnabled = it) },
                                    modifier = Modifier.testTag("admin_ramadan_toggle_switch")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (isAr) "وضع الصيانة" else "Maintenance Mode")
                                Switch(
                                    checked = draftConfig.maintenanceMode,
                                    onCheckedChange = { draftConfig = draftConfig.copy(maintenanceMode = it) }
                                )
                            }
                            OutlinedTextField(
                                value = draftConfig.ramadanBannerMessageAr,
                                onValueChange = { draftConfig = draftConfig.copy(ramadanBannerMessageAr = it.take(180)) },
                                label = { Text(if (isAr) "رسالة رمضان المخصصة (عربي)" else "Ramadan Banner (AR)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = draftConfig.ramadanBannerMessageEn,
                                onValueChange = { draftConfig = draftConfig.copy(ramadanBannerMessageEn = it.take(180)) },
                                label = { Text(if (isAr) "رسالة رمضان المخصصة (إنجليزي)" else "Ramadan Banner (EN)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = draftConfig.bannerMessageAr,
                                onValueChange = { draftConfig = draftConfig.copy(bannerMessageAr = it.take(180)) },
                                label = { Text(if (isAr) "رسالة التنبيه (عربي)" else "Banner Notice (AR)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = draftConfig.bannerMessageEn,
                                onValueChange = { draftConfig = draftConfig.copy(bannerMessageEn = it.take(180)) },
                                label = { Text(if (isAr) "رسالة التنبيه (إنجليزي)" else "Banner Notice (EN)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onSaveAiConfig(draftConfig) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_save_config_button")
                            ) {
                                Text(if (isAr) "حفظ الإعدادات السحابية" else "Save Cloud Config")
                            }
                        }
                    }
                }

                AdminSection.RELEASES -> {
                    item {
                        GlassCard {
                            Text(
                                text = if (isAr) "نشر إصدار جديد في Firestore" else "Publish Release Record",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = releaseVersionName,
                                    onValueChange = { releaseVersionName = it.take(12) },
                                    label = { Text("Version") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = releaseVersionCode,
                                    onValueChange = { releaseVersionCode = it.filter(Char::isDigit).take(4) },
                                    label = { Text("Code") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = releaseTitleAr,
                                onValueChange = { releaseTitleAr = it.take(80) },
                                label = { Text(if (isAr) "عنوان التحديث (عربي)" else "Release Title (AR)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = releaseTitleEn,
                                onValueChange = { releaseTitleEn = it.take(80) },
                                label = { Text(if (isAr) "عنوان التحديث (إنجليزي)" else "Release Title (EN)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = releaseNotesAr,
                                onValueChange = { releaseNotesAr = it.take(240) },
                                label = { Text(if (isAr) "ملاحظات الإصدار" else "Release Notes") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = releaseUrl,
                                onValueChange = { releaseUrl = it.take(240) },
                                label = { Text("HTTPS URL") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (isAr) "تحديث إلزامي" else "Mandatory Update")
                                Switch(checked = releaseMandatory, onCheckedChange = { releaseMandatory = it })
                            }
                            Button(
                                onClick = {
                                    onPublishRelease(
                                        releaseVersionName,
                                        releaseVersionCode.toIntOrNull() ?: 6,
                                        releaseTitleAr.ifBlank { "NOORIX v$releaseVersionName" },
                                        releaseTitleEn.ifBlank { "NOORIX v$releaseVersionName" },
                                        releaseNotesAr,
                                        releaseNotesEn.ifBlank { releaseNotesAr },
                                        releaseUrl,
                                        releaseMandatory
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_publish_release_button")
                            ) {
                                Text(if (isAr) "نشر الإصدار" else "Publish Release")
                            }
                        }
                    }
                }

                AdminSection.MODERATION -> {
                    items(adminState.reports, key = { it.id }) { report ->
                        GlassCard {
                            Text(
                                text = "${if (isAr) "بلاغ" else "Report"} #${report.id.take(8)} • ${report.status}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${if (isAr) "المنشور:" else "Post:"} ${report.targetPostId} — ${report.reason}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (report.status == "pending" || report.status == "open") {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onResolveReport(report.id, report.targetPostId, true, false) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text(if (isAr) "إخفاء المنشور" else "Hide Post")
                                    }
                                    OutlinedButton(
                                        onClick = { onResolveReport(report.id, report.targetPostId, false, true) }
                                    ) {
                                        Text(if (isAr) "تجاهل" else "Dismiss")
                                    }
                                }
                            }
                        }
                    }
                    items(adminState.allPosts.take(15), key = { it.id }) { post ->
                        GlassCard {
                            Text(
                                text = "${post.title} [${post.status}]",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = post.body, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                            Spacer(modifier = Modifier.height(6.dp))
                            val nextStatus = if (post.status == "hidden") "approved" else "hidden"
                            OutlinedButton(onClick = { onSetPostStatus(post.id, nextStatus) }) {
                                Text(
                                    if (nextStatus == "hidden") {
                                        if (isAr) "إخفاء المنشور" else "Hide Post"
                                    } else {
                                        if (isAr) "إعادة النشر" else "Restore Post"
                                    }
                                )
                            }
                        }
                    }
                }

                AdminSection.AUDIT -> {
                    items(adminState.auditLogs.take(40), key = { it.id }) { log ->
                        GlassCard {
                            Text(
                                text = "${log.eventType} (${log.latencyMs}ms)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(text = log.summary, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "Actor: ${log.actorId.take(10)}...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
private fun AdminMetricBox(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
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
