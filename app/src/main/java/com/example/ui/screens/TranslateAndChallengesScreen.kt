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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyChallengeEntity
import com.example.data.model.LanguageCode
import com.example.data.repository.SmartTranslationResult
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.AudioPlayIconButton
import com.example.ui.components.LisanTopBar
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.VioletPrimary

@Composable
fun TranslateScreen(
    selectedLanguage: LanguageCode,
    result: SmartTranslationResult?,
    isTranslating: Boolean,
    onSelectLanguage: (LanguageCode) -> Unit,
    onTranslate: (String, Boolean, LanguageCode) -> Unit,
    onSpeak: (String, String) -> Unit,
    onSaveWord: (String) -> Unit,
    onBack: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var sourceIsArabic by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "الترجمة الذكية",
            subtitle = "ترجمة الكلمات والجمل مع شرح الاستخدام",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { AiNoticeBanner() }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { sourceIsArabic = !sourceIsArabic }) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "تبديل الاتجاه")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (sourceIsArabic) "ع ← ${selectedLanguage.labelAr}" else "${selectedLanguage.labelAr} ← ع")
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text(if (sourceIsArabic) "اكتب كلمة أو جملة بالعربية" else "اكتب باللغة المختارة") },
                    placeholder = { Text("مثال: أريد قهوة من فضلك / شكراً / مرحباً") },
                    minLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("translate_input")
                )
            }

            item {
                Button(
                    onClick = { onTranslate(input, sourceIsArabic, selectedLanguage) },
                    enabled = input.isNotBlank() && !isTranslating,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("translate_submit_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White)
                ) {
                    if (isTranslating) {
                        CircularProgressIndicator(modifier = Modifier.height(20.dp).width(20.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Icon(Icons.Filled.Translate, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ترجمة وشرح الاستخدام")
                    }
                }
            }

            if (result != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = result.translatedText,
                                    fontFamily = JakartaFontFamily,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CyanAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                AudioPlayIconButton(onClick = { onSpeak(result.translatedText, selectedLanguage.code) })
                            }
                            Text(result.phoneticGuide, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Text(result.usageNoteAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = result.exampleSentence,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = { onSaveWord(if (sourceIsArabic) result.translatedText else input) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("حفظ في دفتر المراجعة")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChallengesScreen(
    challenges: List<DailyChallengeEntity>,
    onClaim: (DailyChallengeEntity) -> Unit,
    onBack: () -> Unit
) {
    val daily = challenges.filter { !it.isWeekly }
    val weekly = challenges.filter { it.isWeekly }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "التحديات اليومية والأسبوعية",
            subtitle = "أكمل المهام واجمع النقاط والمكافآت",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("تحديات اليوم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(daily, key = { it.id }) { ch ->
                ChallengeCard(ch = ch, onClaim = { onClaim(ch) })
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text("تحديات الأسبوع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(weekly, key = { it.id }) { ch ->
                ChallengeCard(ch = ch, onClaim = { onClaim(ch) })
            }
        }
    }
}

@Composable
private fun ChallengeCard(ch: DailyChallengeEntity, onClaim: () -> Unit) {
    val progress = (ch.currentCount.toFloat() / maxOf(1, ch.targetCount)).coerceIn(0f, 1f)
    val canClaim = ch.currentCount >= ch.targetCount && !ch.isClaimed

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            when {
                ch.isClaimed -> EmeraldSuccess.copy(alpha = 0.45f)
                canClaim -> AmberStreak.copy(alpha = 0.65f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = if (ch.isClaimed) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = if (ch.isClaimed) EmeraldSuccess else AmberStreak
                    )
                    Text(ch.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text("+${ch.xpReward} XP", style = MaterialTheme.typography.labelLarge, color = CyanAccent, fontWeight = FontWeight.Bold)
            }
            Text(ch.descriptionAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(8.dp)),
                    color = if (ch.isClaimed) EmeraldSuccess else AmberStreak,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text("${ch.currentCount}/${ch.targetCount}", style = MaterialTheme.typography.labelSmall)
            }
            if (canClaim) {
                Button(
                    onClick = onClaim,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claim_challenge_${ch.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("استلام المكافأة (+${ch.xpReward} XP)")
                }
            }
        }
    }
}
