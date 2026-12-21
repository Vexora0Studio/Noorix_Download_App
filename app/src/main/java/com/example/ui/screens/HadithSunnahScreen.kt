package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.HadithBook
import com.example.data.repository.HadithCategory
import com.example.data.repository.HadithEntry
import com.example.data.repository.HadithGrade
import com.example.data.repository.HadithSunnahRepository
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.AmiriFontFamily

@Composable
fun HadithSunnahScreen(
    preferences: UserPreferences,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onSpeakText: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isAr = preferences.language == AppLanguage.ARABIC
    var searchQuery by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf<HadithBook?>(null) }
    var selectedCategory by remember { mutableStateOf<HadithCategory?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }

    val dailyHadith = remember { HadithSunnahRepository.getHadithOfTheDay() }
    val filteredHadiths = remember(searchQuery, selectedBook, selectedCategory, favoritesOnly, favoriteIds) {
        val base = HadithSunnahRepository.filter(searchQuery, selectedBook, selectedCategory)
        if (favoritesOnly) base.filter { it.id in favoriteIds } else base
    }

    val shareHadith: (HadithEntry) -> Unit = { hadith ->
        val bookName = if (isAr) hadith.book.titleAr else hadith.book.titleEn
        val text = buildString {
            appendLine(hadith.arabicText)
            if (!isAr) {
                appendLine()
                appendLine(hadith.englishTranslation)
            }
            appendLine()
            val gradeLabel = if (isAr) hadith.grade.titleAr else hadith.grade.titleEn
            val gradeText = if (hadith.gradeSource.isNotBlank()) "$gradeLabel • ${hadith.gradeSource}" else gradeLabel
            append("$bookName (#${hadith.referenceNumber}) • $gradeText")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, if (isAr) "مشاركة الحديث" else "Share Hadith"))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hadith_sunnah_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "الأحاديث النبوية والسنة" else "Hadith & Sunnah Center",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "الكتب الستة الموثقة • الدرجة والشرح الميسر"
                            } else {
                                "Al-Kutub as-Sittah • Verified grading & Sharh commentary"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Hadith of the Day
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.testTag("hadith_of_the_day_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "حديث اليوم" else "Hadith of the Day",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(shape = RoundedCornerShape(50), color = Color(0xFF10B981).copy(alpha = 0.16f)) {
                        Text(
                            text = buildString {
                                append(if (isAr) dailyHadith.grade.titleAr else dailyHadith.grade.titleEn)
                                if (dailyHadith.gradeSource.isNotBlank()) {
                                    append(" • ")
                                    append(dailyHadith.gradeSource)
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF047857),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = dailyHadith.arabicText,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 35.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isAr) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dailyHadith.englishTranslation,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isAr) {
                        "${dailyHadith.book.titleAr} (${dailyHadith.referenceNumber}) • ${dailyHadith.narratorAr}"
                    } else {
                        "${dailyHadith.book.titleEn} (#${dailyHadith.referenceNumber}) • ${dailyHadith.narratorEn}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Search + Six Books + Categories
        item {
            GlassCard {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text(if (isAr) "ابحث في الأحاديث أو الراوي..." else "Search Hadiths or narrator...") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hadith_search_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isAr) "الكتب الستة:" else "The Six Books:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedBook == null && !favoritesOnly,
                            onClick = {
                                selectedBook = null
                                favoritesOnly = false
                            },
                            label = { Text(if (isAr) "الكل" else "All Books") },
                            modifier = Modifier.testTag("hadith_book_all")
                        )
                    }
                    item {
                        FilterChip(
                            selected = favoritesOnly,
                            onClick = { favoritesOnly = !favoritesOnly },
                            label = { Text(if (isAr) "المفضلة (${favoriteIds.size})" else "Favorites (${favoriteIds.size})") },
                            modifier = Modifier.testTag("hadith_favorites_filter")
                        )
                    }
                    items(HadithBook.entries) { book ->
                        FilterChip(
                            selected = selectedBook == book,
                            onClick = {
                                selectedBook = if (selectedBook == book) null else book
                            },
                            label = { Text(if (isAr) book.titleAr else book.titleEn) },
                            modifier = Modifier.testTag("hadith_book_${book.id}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text(if (isAr) "كل الأبواب" else "All Topics") }
                        )
                    }
                    items(HadithCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(if (isAr) cat.titleAr else cat.titleEn) }
                        )
                    }
                }
            }
        }

        items(filteredHadiths, key = { it.id }) { hadith ->
            val isFav = hadith.id in favoriteIds
            var showSharh by remember(hadith.id) { mutableStateOf(false) }

            GlassCard(modifier = Modifier.testTag("hadith_card_${hadith.id}")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) {
                                "${hadith.book.titleAr} • رقم ${hadith.referenceNumber}"
                            } else {
                                "${hadith.book.titleEn} • #${hadith.referenceNumber}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isAr) hadith.narratorAr else hadith.narratorEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (hadith.grade == HadithGrade.SAHIH) {
                            Color(0xFF10B981).copy(alpha = 0.16f)
                        } else {
                            Color(0xFF0284C7).copy(alpha = 0.14f)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = if (hadith.grade == HadithGrade.SAHIH) Color(0xFF047857) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = buildString {
                                    append(if (isAr) hadith.grade.titleAr else hadith.grade.titleEn)
                                    if (hadith.gradeSource.isNotBlank()) {
                                        append(" • ")
                                        append(hadith.gradeSource)
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (hadith.grade == HadithGrade.SAHIH) Color(0xFF047857) else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = hadith.arabicText,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 35.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isAr) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = hadith.englishTranslation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(visible = showSharh) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = if (isAr) "الشرح والفائدة:" else "Sharh & Lesson:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isAr) hadith.sharhAr else hadith.sharhEn,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showSharh = !showSharh },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (showSharh) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "الشرح" else "Sharh", style = MaterialTheme.typography.labelSmall)
                    }
                    Row {
                        IconButton(
                            onClick = {
                                onSpeakText(
                                    if (isAr) hadith.book.titleAr else hadith.book.titleEn,
                                    if (isAr) hadith.arabicText else hadith.englishTranslation,
                                    if (isAr) "Arabic" else "English"
                                )
                            }
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = if (isAr) "استماع" else "Listen", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { shareHadith(hadith) }) {
                            Icon(Icons.Default.Share, contentDescription = if (isAr) "مشاركة" else "Share", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(
                            onClick = { onToggleFavorite(hadith.id) },
                            modifier = Modifier.testTag("hadith_fav_${hadith.id}")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isAr) "مفضلة" else "Favorite",
                                tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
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
