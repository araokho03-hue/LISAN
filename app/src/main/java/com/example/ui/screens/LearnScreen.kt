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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CefrLevel
import com.example.data.model.LanguageCode
import com.example.data.model.LessonCategory
import com.example.data.model.LessonEntity
import com.example.ui.components.CefrBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LisanTopBar
import com.example.ui.components.PremiumBadge
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.VioletPrimary

@Composable
fun LearnScreen(
    selectedLanguage: LanguageCode,
    selectedLevel: CefrLevel,
    lessons: List<LessonEntity>,
    isPremiumUser: Boolean,
    onSelectLanguage: (LanguageCode) -> Unit,
    onSelectLevel: (CefrLevel) -> Unit,
    onOpenLesson: (LessonEntity) -> Unit,
    onToggleDownload: (LessonEntity) -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenPlacementTest: () -> Unit
) {
    val filtered = lessons.filter {
        it.languageCode == selectedLanguage.code && it.levelCode == selectedLevel.code
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "تعلم اللغات",
            subtitle = "المسار التفاعلي المعتمد (CEFR A1 – C2)"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Language Banner Selector (EN & FR)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LanguageBannerCard(
                        title = "الإنجليزية",
                        subtitle = "English",
                        imageRes = R.drawable.img_banner_en,
                        selected = selectedLanguage == LanguageCode.EN,
                        onClick = { onSelectLanguage(LanguageCode.EN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_lang_en")
                    )
                    LanguageBannerCard(
                        title = "الفرنسية",
                        subtitle = "Français",
                        imageRes = R.drawable.img_banner_fr,
                        selected = selectedLanguage == LanguageCode.FR,
                        onClick = { onSelectLanguage(LanguageCode.FR) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_lang_fr")
                    )
                }
            }

            // CEFR A1-C2 Level Strip
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CefrLevel.entries) { level ->
                        val isSelected = level == selectedLevel
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectLevel(level) },
                            label = {
                                Text(
                                    text = "${level.code} • ${level.titleAr}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VioletPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("level_chip_${level.code}")
                        )
                    }
                }
            }

            // Level Header Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "المستوى ${selectedLevel.code} — ${selectedLevel.titleAr}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = selectedLevel.descAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenPlacementTest)
                                .testTag("learn_placement_button"),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "تحديد المستوى",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.MenuBook,
                        title = "لا توجد دروس منشورة في هذا المستوى بعد",
                        message = "يمكنك إضافة دروس جديدة مباشرة من لوحة التحكم الإدارية."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { lesson ->
                    val locked = lesson.isPremium && !isPremiumUser
                    val cat = LessonCategory.fromKey(lesson.category)
                    val icon = when (cat) {
                        LessonCategory.CONVERSATION -> Icons.Filled.RecordVoiceOver
                        LessonCategory.VOCABULARY -> Icons.Filled.MenuBook
                        LessonCategory.GRAMMAR -> Icons.Filled.Spellcheck
                        LessonCategory.LISTENING -> Icons.Filled.GraphicEq
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                if (locked) onOpenSubscription() else onOpenLesson(lesson)
                            }
                            .testTag("lesson_card_${lesson.id}"),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (lesson.isCompleted) EmeraldSuccess.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            locked -> GoldPremium.copy(alpha = 0.16f)
                                            lesson.isCompleted -> EmeraldSuccess.copy(alpha = 0.16f)
                                            else -> CyanAccent.copy(alpha = 0.16f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        locked -> Icons.Filled.Lock
                                        lesson.isCompleted -> Icons.Filled.CheckCircle
                                        else -> icon
                                    },
                                    contentDescription = cat.labelAr,
                                    tint = when {
                                        locked -> GoldPremium
                                        lesson.isCompleted -> EmeraldSuccess
                                        else -> CyanAccent
                                    }
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = lesson.unitTitleAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = lesson.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CefrBadge(levelCode = cat.labelAr)
                                    Text(
                                        text = "${lesson.durationMinutes} د • +${lesson.xpReward} XP",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (lesson.isPremium) PremiumBadge()
                                }
                            }
                            IconButton(
                                onClick = { onToggleDownload(lesson) },
                                modifier = Modifier.testTag("download_lesson_${lesson.id}")
                            ) {
                                Icon(
                                    imageVector = if (lesson.isDownloaded) Icons.Filled.DownloadDone else Icons.Filled.Download,
                                    contentDescription = "تنزيل للعمل دون إنترنت",
                                    tint = if (lesson.isDownloaded) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
private fun LanguageBannerCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) CyanAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(NavyDeep.copy(alpha = 0.25f), NavyDeep.copy(alpha = 0.85f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    fontFamily = JakartaFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(CyanAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = NavyDeep,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
