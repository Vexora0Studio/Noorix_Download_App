package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.AcademyCertificate
import com.example.data.repository.AcademyCourse
import com.example.data.repository.AcademyProgressState
import com.example.data.repository.IslamicLibraryRepository
import com.example.data.repository.LibraryArticle
import com.example.data.repository.LibraryCategory
import com.example.data.repository.LibraryProgressState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter

@Composable
fun IslamicLibraryScreen(
    preferences: UserPreferences,
    libraryProgress: LibraryProgressState,
    onMarkArticleRead: (String) -> Unit,
    onToggleArticleBookmark: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<LibraryCategory?>(null) }
    var bookmarkedOnly by remember { mutableStateOf(false) }
    var openedArticle by remember { mutableStateOf<LibraryArticle?>(null) }

    openedArticle?.let { article ->
        BackHandler { openedArticle = null }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("library_article_reader"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { openedArticle = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isAr) "رجوع" else "Back")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) article.titleAr else article.titleEn,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) article.category.titleAr else article.category.titleEn,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onToggleArticleBookmark(article.id) }) {
                            Icon(
                                imageVector = if (article.id in libraryProgress.bookmarkedArticleIds) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isAr) "حفظ" else "Bookmark",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            item {
                GlassCard {
                    Text(
                        text = if (isAr) article.bodyAr else article.bodyEn,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isAr) article.sourceNoteAr else article.sourceNoteEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val alreadyRead = article.id in libraryProgress.readArticleIds
                    Button(
                        onClick = { onMarkArticleRead(article.id) },
                        enabled = !alreadyRead,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_mark_read_btn")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (alreadyRead) {
                                if (isAr) "تمت قراءة المقال ✓" else "Article Marked Read ✓"
                            } else {
                                if (isAr) "تحديد كمقروء" else "Mark as Read"
                            }
                        )
                    }
                }
            }
        }
        return
    }

    val filteredArticles = remember(searchQuery, selectedCategory, bookmarkedOnly, libraryProgress) {
        val clean = searchQuery.trim().lowercase()
        IslamicLibraryRepository.articles.filter { article ->
            val catOk = selectedCategory == null || article.category == selectedCategory
            val bmOk = !bookmarkedOnly || article.id in libraryProgress.bookmarkedArticleIds
            val qOk = clean.isEmpty() ||
                article.titleAr.lowercase().contains(clean) ||
                article.titleEn.lowercase().contains(clean) ||
                article.summaryAr.lowercase().contains(clean) ||
                article.summaryEn.lowercase().contains(clean)
            catOk && bmOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("islamic_library_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isAr) "رجوع" else "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "المكتبة الإسلامية الموثقة" else "Authentic Islamic Library",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "مقروء: ${libraryProgress.readArticleIds.size}/${IslamicLibraryRepository.articles.size} • ١٠ أقسام معرفية"
                            } else {
                                "Read: ${libraryProgress.readArticleIds.size}/${IslamicLibraryRepository.articles.size} • 10 Islamic Categories"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(Icons.Default.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            GlassCard {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text(if (isAr) "ابحث في المكتبة..." else "Search library articles...") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null && !bookmarkedOnly,
                            onClick = {
                                selectedCategory = null
                                bookmarkedOnly = false
                            },
                            label = { Text(if (isAr) "كل الأقسام" else "All Topics") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = bookmarkedOnly,
                            onClick = { bookmarkedOnly = !bookmarkedOnly },
                            label = { Text(if (isAr) "المحفوظة (${libraryProgress.bookmarkedArticleIds.size})" else "Saved (${libraryProgress.bookmarkedArticleIds.size})") }
                        )
                    }
                    items(LibraryCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(if (isAr) cat.titleAr else cat.titleEn) }
                        )
                    }
                }
            }
        }

        items(filteredArticles, key = { it.id }) { article ->
            val isRead = article.id in libraryProgress.readArticleIds
            val isBm = article.id in libraryProgress.bookmarkedArticleIds
            GlassCard(
                onClick = { openedArticle = article },
                modifier = Modifier.testTag("library_article_${article.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = if (isAr) article.category.titleAr else article.category.titleEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isRead) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        IconButton(onClick = { onToggleArticleBookmark(article.id) }) {
                            Icon(
                                imageVector = if (isBm) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isBm) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) article.titleAr else article.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) article.summaryAr else article.summaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}

@Composable
fun IslamicAcademyScreen(
    preferences: UserPreferences,
    academyProgress: AcademyProgressState,
    onSubmitLessonQuiz: (AcademyCourse, String, Int) -> Boolean,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    var expandedCourseId by remember { mutableStateOf(IslamicLibraryRepository.academyCourses.first().id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("islamic_academy_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isAr) "رجوع" else "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "أكاديمية نوريكس الإسلامية" else "Noorix Islamic Academy",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "دروس التجويد والصلاة والعقيدة مع اختبارات فورية"
                            } else {
                                "Tajweed, Salah & Aqeedah lessons with quizzes & certificates"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFFC59632))
                }
            }
        }

        if (academyProgress.certificates.isNotEmpty()) {
            item {
                GlassCard(
                    containerColor = Color(0xFFFEF6E4),
                    borderColor = Color(0xFFC59632),
                    modifier = Modifier.testTag("academy_certificates_card")
                ) {
                    Text(
                        text = if (isAr) {
                            "شهادات الإتمام التعليمية غير الرسمية (${academyProgress.certificates.size})"
                        } else {
                            "Unofficial Educational Completion Certificates (${academyProgress.certificates.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    academyProgress.certificates.forEach { cert: AcademyCertificate ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isAr) cert.courseTitleAr else cert.courseTitleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0A1E36)
                                )
                                Text(
                                    text = if (isAr) {
                                        "المتعلم: ${cert.learnerName} • الدرجة: ${cert.scorePct}% • ${cert.issuedDateKey}"
                                    } else {
                                        "Learner: ${cert.learnerName} • Score: ${cert.scorePct}% • ${cert.issuedDateKey}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF476582)
                                )
                                Text(
                                    text = if (isAr) {
                                        "شهادة إتمام تعليمية داخل تطبيق Noorix (غير رسمية / غير معتمدة أكاديمياً)"
                                    } else {
                                        "In-app Noorix educational completion certificate (unofficial / non-accredited)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }
                    }
                }
            }
        }

        items(IslamicLibraryRepository.academyCourses, key = { it.id }) { course ->
            val completedInCourse = course.lessons.count { it.id in academyProgress.completedLessonIds }
            val progressFraction = completedInCourse / course.lessons.size.coerceAtLeast(1).toFloat()
            val isExpanded = expandedCourseId == course.id

            GlassCard(
                onClick = { expandedCourseId = if (isExpanded) "" else course.id },
                modifier = Modifier.testTag("academy_course_${course.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) course.titleAr else course.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) course.descAr else course.descEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "$completedInCourse/${course.lessons.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier.fillMaxWidth()
                )

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        course.lessons.forEach { lesson ->
                            val done = lesson.id in academyProgress.completedLessonIds
                            var selectedOpt by remember(lesson.id) { mutableIntStateOf(-1) }
                            var quizFeedback by remember(lesson.id) { mutableStateOf<Boolean?>(null) }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(
                                    1.dp,
                                    if (done) Color(0xFF10B981) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${lesson.order}. ${if (isAr) lesson.titleAr else lesson.titleEn}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (done) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (isAr) lesson.contentAr else lesson.contentEn,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (isAr) lesson.quiz.questionAr else lesson.quiz.questionEn,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val opts = if (isAr) lesson.quiz.optionsAr else lesson.quiz.optionsEn
                                    opts.forEachIndexed { idx, optLabel ->
                                        OutlinedButton(
                                            onClick = {
                                                selectedOpt = idx
                                                quizFeedback = onSubmitLessonQuiz(course, lesson.id, idx)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp)
                                                .testTag("academy_quiz_${lesson.id}_opt_$idx")
                                        ) {
                                            Text(
                                                text = optLabel,
                                                color = if (selectedOpt == idx && quizFeedback == true) {
                                                    Color(0xFF047857)
                                                } else if (selectedOpt == idx && quizFeedback == false) {
                                                    MaterialTheme.colorScheme.error
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                }
                                            )
                                        }
                                    }
                                    quizFeedback?.let { correct ->
                                        Text(
                                            text = if (correct) {
                                                if (isAr) "إجابة صحيحة! تم إكمال الدرس." else "Correct! Lesson marked complete."
                                            } else {
                                                if (isAr) "حاول مرة أخرى لمراجعة الدرس." else "Review the lesson and try again."
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (correct) Color(0xFF047857) else MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}
