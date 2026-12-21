package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Login
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.auth.NoorixAuthState
import com.example.data.cloud.CloudAiConfig
import com.example.data.cloud.CommunityCategory
import com.example.data.cloud.CommunityComment
import com.example.data.cloud.CommunityPost
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoorixCommunityScreen(
    preferences: UserPreferences,
    authState: NoorixAuthState,
    cloudAiConfig: CloudAiConfig,
    posts: List<CommunityPost>,
    likedPostIds: Set<String>,
    activePostComments: List<CommunityComment>,
    statusMessage: String?,
    onSignIn: (Context) -> Unit,
    onCreatePost: (CommunityCategory, String, String) -> Unit,
    onDeleteOwnPost: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onLoadComments: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onReportPost: (String, String) -> Unit,
    onClearMessage: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    val context = LocalContext.current

    var selectedFilter by remember { mutableStateOf<CommunityCategory?>(null) }
    var newCategory by remember { mutableStateOf(CommunityCategory.REFLECTION) }
    var newTitle by remember { mutableStateOf("") }
    var newBody by remember { mutableStateOf("") }
    var showComposer by remember { mutableStateOf(false) }
    var activeCommentPost by remember { mutableStateOf<CommunityPost?>(null) }
    var commentInput by remember { mutableStateOf("") }
    var reportTargetPost by remember { mutableStateOf<CommunityPost?>(null) }
    var reportReason by remember { mutableStateOf("") }

    val filteredPosts = remember(posts, selectedFilter) {
        if (selectedFilter == null) posts else posts.filter { it.category == selectedFilter?.id }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("community_screen_list"),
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
                    modifier = Modifier.testTag("community_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isAr) "رجوع" else "Back"
                    )
                }
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "مجتمع نوريكس الإسلامي" else "Noorix Islamic Community",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) {
                            "شارك تأملاتك وفوائدك الإيمانية بأمان"
                        } else {
                            "Share Quran reflections, Hadith benefits, and Dua"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        val banner = if (isAr) cloudAiConfig.bannerMessageAr else cloudAiConfig.bannerMessageEn
        if (banner.isNotBlank() || cloudAiConfig.maintenanceMode || !cloudAiConfig.communityEnabled) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF59E0B).copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            !cloudAiConfig.communityEnabled -> if (isAr) {
                                "تم إيقاف النشر المجتمعي مؤقتاً من لوحة الإدارة."
                            } else {
                                "Community posting is temporarily paused by moderators."
                            }
                            cloudAiConfig.maintenanceMode -> if (isAr) {
                                "المنصة في وضع الصيانة المؤقت. $banner"
                            } else {
                                "Platform maintenance active. $banner"
                            }
                            else -> banner
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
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
                        TextButton(onClick = onClearMessage) {
                            Text(if (isAr) "إغلاق" else "Dismiss")
                        }
                    }
                }
            }
        }

        if (preferences.childModeEnabled) {
            item {
                GlassCard(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.testTag("community_child_mode_guard")
                ) {
                    Text(
                        text = if (isAr) "وضع الأطفال مفعّل — المجتمع التفاعلي محمي" else "Child Mode Active — Community Locked",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) {
                            "تم إيقاف النشر والتعليق في المجتمع العام لحماية الأطفال. يمكن للأطفال الاستمتاع بقسم الألعاب والقرآن والأكاديمية بأمان."
                        } else {
                            "Public social posting and commenting are locked while Child Mode is enabled. Kids can safely learn in Quran, Academy, and Games."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (!authState.isSignedIn) {
            item {
                GlassCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ) {
                    Text(
                        text = if (isAr) {
                            "تسجيل الدخول اختياري ومطلوب فقط للمجتمع والمزامنة"
                        } else {
                            "Google Sign-In is optional and required only for Community & Cloud Sync"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) {
                            "سجّل الدخول بحساب Google لقراءة مشاركات المجتمع، كتابة تأملاتك، والإعجاب والتعليق بأمان."
                        } else {
                            "Sign in with Google to read community posts, publish reflections, like, comment, and report content."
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
                            .testTag("community_signin_button")
                    ) {
                        Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (authState.isLoading) {
                                if (isAr) "جارٍ تسجيل الدخول..." else "Signing in..."
                            } else {
                                if (isAr) "تسجيل الدخول عبر Google" else "Sign in with Google"
                            }
                        )
                    }
                }
            }
        } else {
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = authState.displayName.ifBlank { authState.email },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "متصل بحسابك في المجتمع" else "Connected to Noorix Community",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (cloudAiConfig.communityEnabled) {
                            OutlinedButton(
                                onClick = { showComposer = !showComposer },
                                modifier = Modifier.testTag("community_toggle_composer_button")
                            ) {
                                Text(
                                    if (showComposer) {
                                        if (isAr) "إخفاء" else "Hide"
                                    } else {
                                        if (isAr) "مشاركة جديدة" else "New Post"
                                    }
                                )
                            }
                        }
                    }

                    if (showComposer && cloudAiConfig.communityEnabled) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CommunityCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = newCategory == cat,
                                    onClick = { newCategory = cat },
                                    label = { Text(if (isAr) cat.titleAr else cat.titleEn) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it.take(120) },
                            label = { Text(if (isAr) "عنوان المشاركة" else "Post Title") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("community_post_title_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newBody,
                            onValueChange = { newBody = it.take(1200) },
                            label = { Text(if (isAr) "المحتوى الإيماني أو الفائدة" else "Reflection or Question") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("community_post_body_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (newTitle.isNotBlank() && newBody.isNotBlank()) {
                                    onCreatePost(newCategory, newTitle, newBody)
                                    newTitle = ""
                                    newBody = ""
                                    showComposer = false
                                }
                            },
                            enabled = newTitle.isNotBlank() && newBody.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("community_post_submit_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isAr) "نشر في المجتمع" else "Publish Post")
                        }
                    }
                }
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text(if (isAr) "الكل (${posts.size})" else "All (${posts.size})") }
                    )
                    CommunityCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedFilter == cat,
                            onClick = { selectedFilter = cat },
                            label = { Text(if (isAr) cat.titleAr else cat.titleEn) }
                        )
                    }
                }
            }

            if (filteredPosts.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = if (isAr) {
                                "لا توجد مشاركات في هذا القسم حالياً. كن أول من يشارك فائدة أو تأملاً!"
                            } else {
                                "No posts in this category yet. Be the first to share a benefit!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    val cat = CommunityCategory.entries.firstOrNull { it.id == post.category }
                    val isLiked = post.id in likedPostIds
                    val isOwn = post.authorId == authState.uid
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = post.authorName.ifBlank { if (isAr) "عضو نوريكس" else "Noorix Member" },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatPostTimestamp(post.createdAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (cat != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = if (isAr) cat.titleAr else cat.titleEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = post.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = post.body,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onToggleLike(post.id) },
                                    modifier = Modifier.testTag("community_like_${post.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = if (isAr) "إعجاب" else "Like",
                                        tint = if (isLiked) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${post.likesCount}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        activeCommentPost = post
                                        onLoadComments(post.id)
                                    },
                                    modifier = Modifier.testTag("community_comments_${post.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Comment,
                                        contentDescription = if (isAr) "التعليقات" else "Comments",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "${post.commentsCount}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Row {
                                if (isOwn) {
                                    IconButton(
                                        onClick = { onDeleteOwnPost(post.id) },
                                        modifier = Modifier.testTag("community_delete_${post.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = if (isAr) "حذف" else "Delete",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = { reportTargetPost = post },
                                        modifier = Modifier.testTag("community_report_${post.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Flag,
                                            contentDescription = if (isAr) "إبلاغ" else "Report",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }

    activeCommentPost?.let { post ->
        AlertDialog(
            onDismissRequest = { activeCommentPost = null },
            title = {
                Text(
                    text = if (isAr) "التعليقات • ${post.title}" else "Comments • ${post.title}",
                    maxLines = 1
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activePostComments.isEmpty()) {
                        Text(
                            text = if (isAr) "لا توجد تعليقات بعد." else "No comments yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        activePostComments.take(8).forEach { comment ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = comment.authorName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = comment.body,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = commentInput,
                        onValueChange = { commentInput = it.take(500) },
                        label = { Text(if (isAr) "أضف تعليقاً طيباً..." else "Write a helpful comment...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (commentInput.isNotBlank()) {
                            onAddComment(post.id, commentInput)
                            commentInput = ""
                        }
                    },
                    enabled = commentInput.isNotBlank()
                ) {
                    Text(if (isAr) "إرسال" else "Send")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeCommentPost = null }) {
                    Text(if (isAr) "إغلاق" else "Close")
                }
            }
        )
    }

    reportTargetPost?.let { target ->
        AlertDialog(
            onDismissRequest = { reportTargetPost = null },
            title = { Text(if (isAr) "الإبلاغ عن محتوى" else "Report Content") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isAr) {
                            "اكتب سبب الإبلاغ ليتم مراجعته من فريق الإشراف:"
                        } else {
                            "Enter the reason for reporting this post for moderation review:"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it.take(300) },
                        label = { Text(if (isAr) "سبب البلاغ" else "Reason") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reportReason.isNotBlank()) {
                            onReportPost(target.id, reportReason)
                            reportReason = ""
                            reportTargetPost = null
                        }
                    },
                    enabled = reportReason.isNotBlank()
                ) {
                    Text(if (isAr) "إرسال البلاغ" else "Submit Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { reportTargetPost = null }) {
                    Text(if (isAr) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

private fun formatPostTimestamp(millis: Long): String {
    if (millis <= 0L) return ""
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(millis))
    }.getOrDefault("")
}
