package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.LeaderboardEntryEntity
import com.example.data.model.LessonEntity
import com.example.data.model.MistakeEntity
import com.example.data.model.QuizResultEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.VocabEntity
import com.example.ui.components.AudioPlayIconButton
import com.example.ui.components.CefrBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LisanStatPill
import com.example.ui.components.LisanTopBar
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.VioletPrimary

@Composable
fun ReviewNotebookScreen(
    vocabList: List<VocabEntity>,
    mistakes: List<MistakeEntity>,
    onSpeak: (String, String) -> Unit,
    onReviewVocab: (VocabEntity, Int) -> Unit,
    onMarkMistakeReviewed: (Long) -> Unit,
    onDeleteMistake: (Long) -> Unit,
    onBack: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=due/saved, 1=mistakes, 2=mastered
    val savedOrDue = vocabList.filter { it.isSaved && it.masteryLevel < 3 }
    val mastered = vocabList.filter { it.masteryLevel >= 3 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "دفتر المراجعة",
            subtitle = "نظام التكرار المتباعد وتثبيت الأخطاء",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("المراجعة (${savedOrDue.size})") })
                    FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("الأخطاء (${mistakes.size})") })
                    FilterChip(selected = tab == 2, onClick = { tab = 2 }, label = { Text("المُتقَنة (${mastered.size})") })
                }
            }

            when (tab) {
                0 -> {
                    if (savedOrDue.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Bookmark,
                                title = "أحسنت! لا توجد كلمات معلّقة للمراجعة",
                                message = "احفظ كلمات جديدة من الدروس أو من قسم المفردات."
                            )
                        }
                    } else {
                        items(savedOrDue, key = { it.id }) { word ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(word.term, fontFamily = JakartaFontFamily, style = MaterialTheme.typography.titleLarge)
                                            Text(word.translationAr, style = MaterialTheme.typography.bodyMedium, color = CyanAccent)
                                            Text("الفاصل الحالي: ${word.intervalDays} يوم", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        AudioPlayIconButton(onClick = { onSpeak(word.term, word.languageCode) })
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onReviewVocab(word, 1) },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) { Text("صعب", color = RoseError) }
                                        OutlinedButton(
                                            onClick = { onReviewVocab(word, 3) },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) { Text("جيد", color = AmberStreak) }
                                        Button(
                                            onClick = { onReviewVocab(word, 5) },
                                            modifier = Modifier.weight(1f).height(48.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.White)
                                        ) { Text("سهل") }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (mistakes.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.CheckCircle,
                                title = "سجل الأخطاء نظيف!",
                                message = "أي سؤال تخطئ فيه في الاختبارات يُحفظ هنا تلقائياً لمراجعته."
                            )
                        }
                    } else {
                        items(mistakes, key = { it.id }) { m ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (m.reviewed) EmeraldSuccess.copy(alpha = 0.4f) else RoseError.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(m.questionPromptAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("إجابتك السابقة: ${m.userAnswer}", style = MaterialTheme.typography.bodySmall, color = RoseError)
                                    Text("الصواب: ${m.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
                                    Text(m.explanationAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (!m.reviewed) {
                                            OutlinedButton(onClick = { onMarkMistakeReviewed(m.id) }) { Text("تمت المراجعة") }
                                        }
                                        IconButton(onClick = { onDeleteMistake(m.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "حذف الخطأ", tint = RoseError)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (mastered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Stars,
                                title = "ابدأ بإتقان الكلمات",
                                message = "قيّم الكلمات كـ «سهل» لتنتقل إلى قائمة الإتقان."
                            )
                        }
                    } else {
                        items(mastered, key = { it.id }) { word ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(word.term, fontFamily = JakartaFontFamily, style = MaterialTheme.typography.titleMedium)
                                        Text(word.translationAr, style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
                                    }
                                    AudioPlayIconButton(onClick = { onSpeak(word.term, word.languageCode) })
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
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
fun ProgressScreen(
    user: UserProfileEntity,
    lessons: List<LessonEntity>,
    vocabList: List<VocabEntity>,
    quizResults: List<QuizResultEntity>,
    leaderboard: List<LeaderboardEntryEntity>,
    onBack: () -> Unit
) {
    val enLessons = lessons.filter { it.languageCode == "en" }
    val frLessons = lessons.filter { it.languageCode == "fr" }
    val enDone = enLessons.count { it.isCompleted }
    val frDone = frLessons.count { it.isCompleted }
    val overallPct = if (lessons.isEmpty()) 0f else lessons.count { it.isCompleted }.toFloat() / lessons.size
    val masteredCount = vocabList.count { it.masteryLevel >= 3 }

    val mergedLeaderboard = remember(leaderboard, user) {
        (leaderboard + LeaderboardEntryEntity(
            id = user.id,
            displayName = "${user.name} (أنت)",
            levelBadge = user.englishLevel,
            languageLabel = if (user.activeLanguage == "fr") "الفرنسية" else "الإنجليزية",
            xp = user.xp,
            streakDays = user.streakDays,
            isCurrentUser = true
        )).sortedByDescending { it.xp }
    }

    val badges = listOf(
        Triple("أول خطوة", "أكملت أول درس", lessons.any { it.isCompleted }),
        Triple("سلسلة متواصلة", "حافظت على 3 أيام متتالية", user.streakDays >= 3),
        Triple("جامع الكلمات", "أتقنت 3 كلمات أو أكثر", masteredCount >= 3),
        Triple("خبير الاختبارات", "اجتزت اختبارين بنجاح", quizResults.size >= 2),
        Triple("نجم لِسَان", "جمعت 500 XP", user.xp >= 500)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "تقدمي وإنجازاتي",
            subtitle = "إحصائيات الإنجليزية والفرنسية ولوحة الشرف",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Overall Ring Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                            val trackColor = MaterialTheme.colorScheme.surfaceVariant
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(trackColor, -90f, 360f, false, style = Stroke(12.dp.toPx(), cap = StrokeCap.Round))
                                drawArc(CyanAccent, -90f, 360f * overallPct, false, style = Stroke(12.dp.toPx(), cap = StrokeCap.Round))
                            }
                            Text(
                                text = "${(overallPct * 100).toInt()}%",
                                fontFamily = JakartaFontFamily,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                            Text("المستوى العام", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("الإنجليزية: ${user.englishLevel} ($enDone/${enLessons.size})", style = MaterialTheme.typography.bodySmall)
                            Text("الفرنسية: ${user.frenchLevel} ($frDone/${frLessons.size})", style = MaterialTheme.typography.bodySmall)
                            Text("كلمات مُتقَنة: $masteredCount", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LisanStatPill(Icons.Filled.Stars, "${user.xp} XP", "مجموع النقاط", CyanAccent, Modifier.weight(1f))
                    LisanStatPill(Icons.Filled.LocalFireDepartment, "${user.streakDays} أيام", "سلسلة التعلم", AmberStreak, Modifier.weight(1f))
                }
            }

            // Per-CEFR Bars
            item {
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("التقدم حسب مستويات CEFR", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        CefrLevel.entries.forEach { lvl ->
                            val lvlLessons = lessons.filter { it.levelCode == lvl.code }
                            val done = lvlLessons.count { it.isCompleted }
                            val p = if (lvlLessons.isEmpty()) 0f else done.toFloat() / lvlLessons.size
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CefrBadge(levelCode = lvl.code)
                                LinearProgressIndicator(
                                    progress = { p },
                                    modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(8.dp)),
                                    color = VioletPrimary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Text("$done/${lvlLessons.size}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Badges
            item {
                Text("الشارات والإنجازات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(badges) { (name, desc, unlocked) ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (unlocked) GoldPremium.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(
                            Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = if (unlocked) GoldPremium else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (unlocked) Text("مفتوحة ✓", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }
                }
            }

            // Leaderboard
            item {
                Text("ترتيب المتعلمين", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(mergedLeaderboard.withIndex().toList()) { (idx, entry) ->
                Surface(
                    modifier = Modifier.fillMaxWidth().testTag("leaderboard_row_$idx"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (entry.isCurrentUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (entry.isCurrentUser) CyanAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(CircleShape).background(if (idx == 0) GoldPremium else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${idx + 1}", fontFamily = JakartaFontFamily, fontWeight = FontWeight.Bold, color = if (idx == 0) Color.Black else MaterialTheme.colorScheme.onSurface)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${entry.languageLabel} • ${entry.levelBadge}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberStreak, modifier = Modifier.size(16.dp))
                            Text("${entry.xp} XP", fontFamily = JakartaFontFamily, fontWeight = FontWeight.Bold, color = CyanAccent)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
