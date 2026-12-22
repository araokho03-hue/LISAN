package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LessonEntity
import com.example.data.model.VocabEntity
import com.example.data.model.parseExamples
import com.example.ui.components.AudioPlayIconButton
import com.example.ui.components.CefrBadge
import com.example.ui.components.LisanTopBar
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.VioletPrimary

@Composable
fun LessonDetailScreen(
    lesson: LessonEntity,
    lessonVocab: List<VocabEntity>,
    onBack: () -> Unit,
    onSpeak: (String, String) -> Unit,
    onToggleVocabSaved: (VocabEntity) -> Unit,
    onToggleDownload: (LessonEntity) -> Unit,
    onCompleteLesson: (LessonEntity) -> Unit,
    onStartQuiz: (String) -> Unit
) {
    val examples = lesson.examplesSerialized.parseExamples()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = lesson.titleAr,
            subtitle = "${lesson.languageCode.uppercase()} • ${lesson.levelCode} • ${lesson.durationMinutes} د",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { onToggleDownload(lesson) },
                    modifier = Modifier.testTag("lesson_detail_download_button")
                ) {
                    Icon(
                        imageVector = if (lesson.isDownloaded) Icons.Filled.DownloadDone else Icons.Filled.Download,
                        contentDescription = "تنزيل الدرس للعمل دون إنترنت",
                        tint = if (lesson.isDownloaded) EmeraldSuccess else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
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
                            CefrBadge(levelCode = "${lesson.levelCode} • ${lesson.unitTitleAr}")
                            if (lesson.isCompleted) {
                                CefrBadge(
                                    levelCode = "مكتمل ${lesson.bestScorePercent}%",
                                    containerColor = EmeraldSuccess.copy(alpha = 0.16f),
                                    contentColor = EmeraldSuccess
                                )
                            }
                        }
                        Text(
                            text = lesson.titleTarget,
                            fontFamily = JakartaFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "استمع إلى ملخص الدرس الصوتي",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            AudioPlayIconButton(onClick = { onSpeak(lesson.audioPhrase, lesson.languageCode) })
                        }
                    }
                }
            }

            // Arabic Explanation
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "الشرح المبسط بالعربية",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = lesson.explanationAr,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (lesson.grammarFormula.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = VioletPrimary.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = lesson.grammarFormula,
                                    fontFamily = JakartaFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Examples
            if (examples.isNotEmpty()) {
                item {
                    Text(
                        text = "أمثلة عملية مع النطق",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(examples) { ex ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = ex.target,
                                    fontFamily = JakartaFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = ex.phonetic,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanAccent
                                )
                                Text(
                                    text = ex.arabic,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            AudioPlayIconButton(onClick = { onSpeak(ex.target, lesson.languageCode) })
                        }
                    }
                }
            }

            // Vocabulary linked to this lesson
            if (lessonVocab.isNotEmpty()) {
                item {
                    Text(
                        text = "الكلمات الجديدة",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(lessonVocab, key = { it.id }) { word ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = word.term,
                                    fontFamily = JakartaFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${word.translationAr}  ${word.phonetic}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            AudioPlayIconButton(onClick = { onSpeak(word.term, word.languageCode) })
                            IconButton(
                                onClick = { onToggleVocabSaved(word) },
                                modifier = Modifier.testTag("vocab_bookmark_${word.id}")
                            ) {
                                Icon(
                                    imageVector = if (word.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "حفظ الكلمة",
                                    tint = if (word.isSaved) CyanAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Completion + Quiz CTAs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onStartQuiz(lesson.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_lesson_quiz_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VioletPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ابدأ اختبار نهاية الدرس")
                    }
                    OutlinedButton(
                        onClick = { onCompleteLesson(lesson) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("complete_lesson_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (lesson.isCompleted) "مكتمل — أعد المراجعة (+10 XP)" else "تحديد الدرس كمكتمل (+${lesson.xpReward} XP)")
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
