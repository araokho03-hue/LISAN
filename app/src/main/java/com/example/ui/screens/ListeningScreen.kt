package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.LanguageCode
import com.example.data.voice.SpeechHelper
import com.example.ui.components.LisanTopBar
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoseError
import com.example.ui.theme.VioletPrimary

private data class PracticePhrase(
    val languageCode: String,
    val level: String,
    val target: String,
    val phonetic: String,
    val arabic: String
)

private val listeningDrills = listOf(
    PracticePhrase("en", "A1", "Good morning, nice to meet you.", "/ɡʊd ˈmɔːrnɪŋ naɪs tu miːt juː/", "صباح الخير، سعيد بلقائك."),
    PracticePhrase("en", "A1", "Can I have a cup of coffee, please?", "/kæn aɪ hæv ə kʌp əv ˈkɒfi pliːz/", "هل يمكنني الحصول على كوب قهوة من فضلك؟"),
    PracticePhrase("en", "A2", "Excuse me, how do I get to the station?", "/ɪkˈskjuːz mi haʊ du aɪ ɡet tə ðə ˈsteɪʃən/", "عفواً، كيف أصل إلى المحطة؟"),
    PracticePhrase("en", "B1", "Learning a new language opens many doors.", "/ˈlɜːrnɪŋ ə njuː ˈlæŋɡwɪdʒ ˈoʊpənz ˈmeni dɔːrz/", "تعلم لغة جديدة يفتح العديد من الأبواب."),
    PracticePhrase("fr", "A1", "Bonjour, je m'appelle Omar.", "/bɔ̃.ʒuʁ ʒə ma.pɛl o.maʁ/", "مرحباً، اسمي عمر."),
    PracticePhrase("fr", "A1", "Je voudrais un croissant, s'il vous plaît.", "/ʒə vu.dʁɛ œ̃ kʁwa.sɑ̃ sil vu plɛ/", "أريد كرواسان من فضلك."),
    PracticePhrase("fr", "A2", "J'ai visité Paris l'été dernier.", "/ʒe vi.zi.te pa.ʁi le.te dɛʁ.nje/", "زرت باريس الصيف الماضي."),
    PracticePhrase("fr", "B1", "À mon avis, c'est une excellente idée.", "/a mɔ̃.n‿a.vi sɛ.t‿yn ɛk.sɛ.lɑ̃t i.de/", "في رأيي، إنها فكرة ممتازة.")
)

@Composable
fun ListeningScreen(
    selectedLanguage: LanguageCode,
    speechSpeed: Float,
    speechHelper: SpeechHelper,
    onSelectLanguage: (LanguageCode) -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onPracticed: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isListening by speechHelper.isListening.collectAsState()
    val voiceError by speechHelper.voiceError.collectAsState()

    val phrases = listeningDrills.filter { it.languageCode == selectedLanguage.code }
    var activeIndex by remember(selectedLanguage) { mutableIntStateOf(0) }
    val active = phrases.getOrElse(activeIndex) { phrases.first() }
    var recognizedText by remember(active) { mutableStateOf("") }
    var matchScore by remember(active) { mutableStateOf<Int?>(null) }
    var permissionDeniedMsg by remember { mutableStateOf<String?>(null) }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMsg = null
            speechHelper.startListening(selectedLanguage.bcp47) { spoken ->
                recognizedText = spoken
                matchScore = computeSimilarityPercent(active.target, spoken)
                if (matchScore ?: 0 >= 60) onPracticed()
            }
        } else {
            permissionDeniedMsg = "يرجى منح إذن الميكروفون لتدريب النطق الصوتي."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "الاستماع والنطق",
            subtitle = "استمع للسرعة المناسبة ثم كرر بصوتك",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
            }

            // Speed Selector
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "سرعة النطق:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf(0.7f to "بطيء 0.7x", 1.0f to "عادي 1.0x", 1.25f to "سريع 1.25x").forEach { (spd, lbl) ->
                        FilterChip(
                            selected = kotlin.math.abs(speechSpeed - spd) < 0.05f,
                            onClick = { onSpeedChanged(spd) },
                            label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            // Active Practice Studio Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "جملة التدريب (${active.level})",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanAccent
                        )
                        Text(
                            text = active.target,
                            fontFamily = JakartaFontFamily,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = active.phonetic,
                            fontFamily = JakartaFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = active.arabic,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { speechHelper.speak(active.target, selectedLanguage.bcp47, speechSpeed) },
                                modifier = Modifier.weight(1f).height(50.dp).testTag("listening_play_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("استمع")
                            }
                            Button(
                                onClick = {
                                    if (isListening) {
                                        speechHelper.stopListening()
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            permissionDeniedMsg = null
                                            speechHelper.startListening(selectedLanguage.bcp47) { spoken ->
                                                recognizedText = spoken
                                                matchScore = computeSimilarityPercent(active.target, spoken)
                                                if ((matchScore ?: 0) >= 60) onPracticed()
                                            }
                                        } else {
                                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(50.dp).testTag("listening_record_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isListening) RoseError else VioletPrimary,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(if (isListening) Icons.Filled.Stop else Icons.Filled.Mic, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isListening) "إيقاف" else "تحدث الآن")
                            }
                        }

                        if (!permissionDeniedMsg.isNullOrBlank() || !voiceError.isNullOrBlank()) {
                            Text(
                                text = permissionDeniedMsg ?: voiceError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberStreak
                            )
                        }

                        if (recognizedText.isNotBlank()) {
                            val score = matchScore ?: 0
                            val color = when {
                                score >= 75 -> EmeraldSuccess
                                score >= 45 -> AmberStreak
                                else -> RoseError
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = color.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "دقة التطابق: $score%",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = color,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ما سمعناه: \"$recognizedText\"",
                                        fontFamily = JakartaFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "قائمة جمل التدريب",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(phrases.withIndex().toList()) { (idx, item) ->
                val isSelected = idx == activeIndex
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isSelected) CyanAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    onClick = { activeIndex = idx }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) CyanAccent else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = if (isSelected) NavyDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.target, fontFamily = JakartaFontFamily, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(item.arabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

private fun computeSimilarityPercent(expected: String, actual: String): Int {
    val cleanA = expected.lowercase().replace(Regex("[^a-zàâäéèêëïîôöùûüç\\s]"), "").split(Regex("\\s+")).filter { it.isNotBlank() }
    val cleanB = actual.lowercase().replace(Regex("[^a-zàâäéèêëïîôöùûüç\\s]"), "").split(Regex("\\s+")).filter { it.isNotBlank() }.toSet()
    if (cleanA.isEmpty()) return 0
    val matches = cleanA.count { it in cleanB }
    return ((matches * 100f) / cleanA.size).toInt().coerceIn(0, 100)
}
