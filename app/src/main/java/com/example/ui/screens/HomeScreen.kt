package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AnnouncementEntity
import com.example.data.model.CefrLevel
import com.example.data.model.DailyChallengeEntity
import com.example.data.model.LanguageCode
import com.example.data.model.LessonEntity
import com.example.data.model.UserProfileEntity
import com.example.ui.components.CefrBadge
import com.example.ui.components.LisanStatPill
import com.example.ui.components.OfflineModeChip
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletPrimary

private data class HubShortcut(
    val title: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit,
    val testTag: String
)

@Composable
fun HomeScreen(
    user: UserProfileEntity,
    lessons: List<LessonEntity>,
    challenges: List<DailyChallengeEntity>,
    announcements: List<AnnouncementEntity>,
    darkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenVocab: () -> Unit,
    onOpenGrammar: () -> Unit,
    onOpenListening: () -> Unit,
    onOpenTutor: () -> Unit,
    onOpenTranslate: () -> Unit,
    onOpenQuiz: (String) -> Unit,
    onOpenPlacementTest: () -> Unit,
    onOpenChallenges: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val activeLang = LanguageCode.fromCode(user.activeLanguage)
    val levelCode = if (activeLang == LanguageCode.EN) user.englishLevel else user.frenchLevel
    val activeLevel = CefrLevel.fromCode(levelCode)

    val completedCount = lessons.count { it.isCompleted }
    val totalLessons = maxOf(1, lessons.size)
    val overallProgress = completedCount.toFloat() / totalLessons.toFloat()

    val lastLesson = lessons.firstOrNull { it.id == user.lastLessonId }
        ?: lessons.firstOrNull { it.languageCode == activeLang.code && !it.isCompleted }
        ?: lessons.firstOrNull()

    val recommendedLesson = lessons.firstOrNull {
        it.languageCode == activeLang.code && it.levelCode == activeLevel.code && !it.isCompleted
    } ?: lessons.firstOrNull { !it.isCompleted } ?: lastLesson

    val dailyChallenge = challenges.firstOrNull { !it.isWeekly && !it.isClaimed } ?: challenges.firstOrNull()
    val latestAnnouncement = announcements.firstOrNull { it.isActive }

    val shortcuts = listOf(
        HubShortcut("تعلم اللغات", Icons.Filled.School, CyanAccent, onOpenLearn, "hub_learn"),
        HubShortcut("المفردات", Icons.AutoMirrored.Filled.MenuBook, VioletBright, onOpenVocab, "hub_vocab"),
        HubShortcut("القواعد", Icons.Filled.Spellcheck, EmeraldSuccess, onOpenGrammar, "hub_grammar"),
        HubShortcut("الاستماع والنطق", Icons.Filled.GraphicEq, CyanAccent, onOpenListening, "hub_listening"),
        HubShortcut("الأستاذ الذكي", Icons.Filled.AutoAwesome, VioletPrimary, onOpenTutor, "hub_tutor"),
        HubShortcut("الترجمة الذكية", Icons.Filled.Translate, AmberStreak, onOpenTranslate, "hub_translate"),
        HubShortcut("الاختبارات", Icons.Filled.Quiz, EmeraldSuccess, { onOpenQuiz(lastLesson?.id ?: "en_a1_1") }, "hub_quiz"),
        HubShortcut("التحديات", Icons.Filled.EmojiEvents, AmberStreak, onOpenChallenges, "hub_challenges"),
        HubShortcut("دفتر المراجعة", Icons.Filled.Bookmark, VioletBright, onOpenReview, "hub_review"),
        HubShortcut("تقدمي", Icons.Filled.BarChart, CyanAccent, onOpenProgress, "hub_progress")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Hero Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = NavyDeep
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_lisan),
                        contentDescription = "خلفية منصة لسان لتعليم اللغات",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(224.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(224.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        NavyDeep.copy(alpha = 0.45f),
                                        NavyDeep.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(VioletPrimary, CyanAccent))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.name.take(1),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "أهلاً، ${user.name}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "تعلم اليوم، وتحدث بثقة غداً",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                            IconButton(
                                onClick = onToggleDarkMode,
                                modifier = Modifier.testTag("home_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = "تبديل الوضع الداكن والفاتح",
                                    tint = Color.White
                                )
                            }
                            if (user.isAdmin) {
                                IconButton(
                                    onClick = onOpenAdmin,
                                    modifier = Modifier.testTag("home_admin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = "لوحة التحكم الإدارية",
                                        tint = CyanAccent
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CefrBadge(
                                levelCode = "${activeLang.labelAr} • ${activeLevel.code}",
                                containerColor = CyanAccent.copy(alpha = 0.22f),
                                contentColor = Color.White
                            )
                            OfflineModeChip()
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "التقدم العام ($completedCount من ${lessons.size} درس)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                                Text(
                                    text = "${(overallProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CyanAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { overallProgress.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = CyanAccent,
                                trackColor = Color.White.copy(alpha = 0.18f)
                            )
                        }
                    }
                }
            }
        }

        // Announcement Banner from Admin Dashboard
        if (latestAnnouncement != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latestAnnouncement.titleAr,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = latestAnnouncement.bodyAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Stats Row: Streak + XP
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LisanStatPill(
                    icon = Icons.Filled.LocalFireDepartment,
                    value = "${user.streakDays} أيام",
                    label = "السلسلة المتتالية",
                    accent = AmberStreak,
                    modifier = Modifier.weight(1f)
                )
                LisanStatPill(
                    icon = Icons.Filled.Stars,
                    value = "${user.xp} XP",
                    label = "النقاط المكتسبة",
                    accent = CyanAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Continue Last Lesson Card
        if (lastLesson != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("continue_lesson_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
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
                                text = "متابعة آخر درس",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            CefrBadge(levelCode = "${lastLesson.languageCode.uppercase()} • ${lastLesson.levelCode}")
                        }
                        Text(
                            text = lastLesson.titleAr,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = lastLesson.titleTarget,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { onOpenLesson(lastLesson.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("continue_learning_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VioletPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("متابعة التعلم الآن")
                        }
                    }
                }
            }
        }

        // Smart Tutor Shortcut
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenTutor)
                    .testTag("home_tutor_shortcut"),
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(listOf(NavyDeep, VioletPrimary.copy(alpha = 0.85f)))
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_tutor_avatar),
                            contentDescription = "الأستاذ الذكي لِسَان",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "الأستاذ الذكي LISAN AI",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تدرّب على المحادثة الصوتية وتصحيح الأخطاء (6 أوضاع تعليمية)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = CyanAccent
                        )
                    }
                }
            }
        }

        // Placement Test Prompt if not yet completed
        if (!user.placementCompleted) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenPlacementTest)
                        .testTag("placement_test_banner"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Quiz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "حدّد مستواك بدقة (اختبار تحديد المستوى)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "اختر مسارك المناسب من A1 إلى C2 خلال دقيقتين",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Today's Challenge + Recommended Lesson
        if (dailyChallenge != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenChallenges),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, AmberStreak.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberStreak, modifier = Modifier.size(20.dp))
                                Text("تحدي اليوم", style = MaterialTheme.typography.titleSmall, color = AmberStreak, fontWeight = FontWeight.Bold)
                            }
                            Text("+${dailyChallenge.xpReward} XP", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                        }
                        Text(dailyChallenge.titleAr, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        LinearProgressIndicator(
                            progress = { (dailyChallenge.currentCount.toFloat() / maxOf(1, dailyChallenge.targetCount)).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = AmberStreak,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        if (recommendedLesson != null && recommendedLesson.id != lastLesson?.id) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenLesson(recommendedLesson.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldSuccess.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.School, contentDescription = null, tint = EmeraldSuccess)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("اقتراح الدرس اليومي", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                            Text(recommendedLesson.titleAr, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        CefrBadge(levelCode = recommendedLesson.levelCode)
                    }
                }
            }
        }

        // 10 Sections Grid
        item {
            Text(
                text = "أقسام المنصة",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                shortcuts.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(onClick = item.onClick)
                                    .testTag(item.testTag),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(item.accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.title,
                                            tint = item.accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
