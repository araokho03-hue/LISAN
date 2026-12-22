package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.LanguageCode
import com.example.data.model.LessonEntity
import com.example.data.model.VocabEntity
import com.example.data.model.parseExamples
import com.example.ui.components.AudioPlayIconButton
import com.example.ui.components.CefrBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LisanTopBar
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.VioletPrimary

@Composable
fun VocabScreen(
    vocabList: List<VocabEntity>,
    selectedLanguage: LanguageCode,
    onSelectLanguage: (LanguageCode) -> Unit,
    onSpeak: (String, String) -> Unit,
    onToggleSaved: (VocabEntity) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filterLevel by remember { mutableStateOf<String?>(null) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val filtered = vocabList.filter { item ->
        item.languageCode == selectedLanguage.code &&
            (filterLevel == null || item.levelCode == filterLevel) &&
            (query.isBlank() ||
                item.term.contains(query, ignoreCase = true) ||
                item.translationAr.contains(query, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "الكلمات والمفردات",
            subtitle = "استمع، احفظ، وراجع بالبطاقات التفاعلية",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث عن كلمة أو معنى...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("vocab_search_input")
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedLanguage == LanguageCode.EN,
                        onClick = { onSelectLanguage(LanguageCode.EN) },
                        label = { Text("الإنجليزية") }
                    )
                    FilterChip(
                        selected = selectedLanguage == LanguageCode.FR,
                        onClick = { onSelectLanguage(LanguageCode.FR) },
                        label = { Text("الفرنسية") }
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filterLevel == null,
                            onClick = { filterLevel = null },
                            label = { Text("الكل") }
                        )
                    }
                    items(CefrLevel.entries) { lvl ->
                        FilterChip(
                            selected = filterLevel == lvl.code,
                            onClick = { filterLevel = if (filterLevel == lvl.code) null else lvl.code },
                            label = { Text(lvl.code, fontFamily = JakartaFontFamily) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.MenuBook,
                        title = "لا توجد كلمات مطابقة",
                        message = "جرّب تغيير البحث أو اختيار مستوى آخر."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { word ->
                    val expanded = expandedId == word.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { expandedId = if (expanded) null else word.id }
                            .testTag("vocab_card_${word.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (word.masteryLevel >= 3) EmeraldSuccess.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = word.term,
                                            fontFamily = JakartaFontFamily,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        CefrBadge(levelCode = word.levelCode)
                                    }
                                    if (word.phonetic.isNotBlank()) {
                                        Text(
                                            text = word.phonetic,
                                            fontFamily = JakartaFontFamily,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CyanAccent
                                        )
                                    }
                                    Text(
                                        text = word.translationAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                AudioPlayIconButton(onClick = { onSpeak(word.term, word.languageCode) })
                                IconButton(
                                    onClick = { onToggleSaved(word) },
                                    modifier = Modifier.testTag("vocab_save_${word.id}")
                                ) {
                                    Icon(
                                        imageVector = if (word.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "حفظ الكلمة",
                                        tint = if (word.isSaved) CyanAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expanded) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = word.exampleTarget,
                                            fontFamily = JakartaFontFamily,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = word.exampleAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = when (word.masteryLevel) {
                                                3 -> "الحالة: مُتقَنة ✓"
                                                2 -> "الحالة: مألوفة"
                                                1 -> "الحالة: قيد التعلم"
                                                else -> "الحالة: جديدة"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (word.masteryLevel >= 3) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
fun GrammarScreen(
    lessons: List<LessonEntity>,
    selectedLanguage: LanguageCode,
    onSelectLanguage: (LanguageCode) -> Unit,
    onSpeak: (String, String) -> Unit,
    onStartQuiz: (String) -> Unit,
    onBack: () -> Unit
) {
    val grammarLessons = lessons.filter {
        it.languageCode == selectedLanguage.code && it.category == "grammar"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "القواعد",
            subtitle = "شروح مبسطة بالعربية مع تمارين فورية",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedLanguage == LanguageCode.EN,
                        onClick = { onSelectLanguage(LanguageCode.EN) },
                        label = { Text("قواعد الإنجليزية") }
                    )
                    FilterChip(
                        selected = selectedLanguage == LanguageCode.FR,
                        onClick = { onSelectLanguage(LanguageCode.FR) },
                        label = { Text("قواعد الفرنسية") }
                    )
                }
            }

            if (grammarLessons.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Spellcheck,
                        title = "لا توجد دروس قواعد حالياً",
                        message = "يمكن إضافتها مباشرة من لوحة التحكم الإدارية."
                    )
                }
            } else {
                items(grammarLessons, key = { it.id }) { lesson ->
                    val examples = lesson.examplesSerialized.parseExamples()
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = lesson.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                CefrBadge(levelCode = lesson.levelCode)
                            }
                            if (lesson.grammarFormula.isNotBlank()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = VioletPrimary.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = lesson.grammarFormula,
                                        fontFamily = JakartaFontFamily,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CyanAccent,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            Text(
                                text = lesson.explanationAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            examples.take(2).forEach { ex ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ex.target,
                                            fontFamily = JakartaFontFamily,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = ex.arabic,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AudioPlayIconButton(onClick = { onSpeak(ex.target, lesson.languageCode) })
                                }
                            }
                            Button(
                                onClick = { onStartQuiz(lesson.id) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VioletPrimary,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null)
                                Text("  تمرّن على هذه القاعدة")
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
