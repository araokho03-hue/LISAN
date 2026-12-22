package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.QuestionType
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.parseMatchingPairs
import com.example.data.model.parseOptions
import com.example.ui.components.CefrBadge
import com.example.ui.components.LisanTopBar
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.VioletPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    title: String,
    lessonId: String,
    languageCode: String,
    levelCode: String,
    isPlacementTest: Boolean,
    questions: List<QuizQuestionEntity>,
    onSpeak: (String, String) -> Unit,
    onLogMistake: (QuizQuestionEntity, String) -> Unit,
    onQuizFinished: (score: Int, total: Int) -> Unit,
    onBack: () -> Unit
) {
    if (questions.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            LisanTopBar(title = title, onBack = onBack)
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("لا توجد أسئلة مرتبطة بهذا الدرس حالياً.", style = MaterialTheme.typography.titleMedium)
            }
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }
    val selectedOrderWords = remember(currentIndex) { mutableStateListOf<String>() }
    val wrongLog = remember { mutableStateListOf<Pair<QuizQuestionEntity, String>>() }

    val q = questions.getOrNull(currentIndex) ?: questions.first()
    val qType = QuestionType.fromKey(q.type)
    val options = q.optionsSerialized.parseOptions()

    // Matching state
    var activeLeft by remember(currentIndex) { mutableStateOf<String?>(null) }
    val matchedPairs = remember(currentIndex) { mutableStateListOf<String>() }
    val pairs = remember(q.id) { q.optionsSerialized.parseMatchingPairs() }
    val rightShuffled = remember(q.id) { pairs.map { it.second }.reversed() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = if (isPlacementTest) "اختبار تحديد المستوى" else title,
            subtitle = if (finished) "النتيجة النهائية" else "سؤال ${currentIndex + 1} من ${questions.size}",
            onBack = onBack
        )

        if (finished) {
            val pct = (score * 100) / maxOf(1, questions.size)
            val suggestedLevel = when {
                pct >= 85 -> "B2"
                pct >= 70 -> "B1"
                pct >= 50 -> "A2"
                else -> "A1"
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.height(52.dp).width(52.dp))
                            Text("أتممت الاختبار بنجاح!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("$score / ${questions.size}  ($pct%)", fontFamily = JakartaFontFamily, style = MaterialTheme.typography.displaySmall, color = CyanAccent)
                            if (isPlacementTest) {
                                CefrBadge(levelCode = "المستوى المقترح: $suggestedLevel")
                            }
                            Text(
                                text = "تم حفظ النتيجة وتحديث نقاط XP، كما أُضيفت الأخطاء إلى دفتر المراجعة.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (wrongLog.isNotEmpty()) {
                    item {
                        Text("مراجعة الإجابات التي تحتاج تركيزاً", style = MaterialTheme.typography.titleMedium)
                    }
                    items(wrongLog.size) { i ->
                        val (wq, ua) = wrongLog[i]
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, RoseError.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(wq.promptAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("إجابتك: $ua", style = MaterialTheme.typography.bodySmall, color = RoseError)
                                Text("الإجابة الصحيحة: ${wq.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
                                Text(wq.explanationAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_done_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White)
                    ) {
                        Text("العودة إلى التعلم")
                    }
                }
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LinearProgressIndicator(
                progress = { ((currentIndex + 1).toFloat() / questions.size).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                color = CyanAccent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CefrBadge(levelCode = qType.labelAr)
                Text("النتيجة: $score", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(q.promptAr, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            if (q.targetText.isNotBlank()) {
                                Text(
                                    text = q.targetText,
                                    fontFamily = JakartaFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyanAccent
                                )
                            }
                            if (qType == QuestionType.LISTENING) {
                                OutlinedButton(
                                    onClick = { onSpeak(q.targetText, q.languageCode) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("استمع للجملة")
                                }
                            }
                        }
                    }
                }

                // Render input widget per question type
                when (qType) {
                    QuestionType.WORD_ORDER -> {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("جملتك:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = if (selectedOrderWords.isEmpty()) "اضغط على الكلمات بالترتيب الصحيح" else selectedOrderWords.joinToString(" "),
                                        fontFamily = JakartaFontFamily,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!answered && selectedOrderWords.isNotEmpty()) {
                                        OutlinedButton(onClick = { selectedOrderWords.clear() }) {
                                            Icon(Icons.Filled.Refresh, contentDescription = null)
                                            Text("  مسح الترتيب")
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                options.forEach { token ->
                                    val used = selectedOrderWords.contains(token)
                                    FilterChip(
                                        selected = used,
                                        onClick = {
                                            if (!answered) {
                                                if (used) selectedOrderWords.remove(token) else selectedOrderWords.add(token)
                                            }
                                        },
                                        label = { Text(token, fontFamily = JakartaFontFamily) }
                                    )
                                }
                            }
                        }
                    }

                    QuestionType.MATCHING -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pairs.forEach { (left, _) ->
                                        val isMatched = matchedPairs.contains(left)
                                        val isActive = activeLeft == left
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable(enabled = !answered && !isMatched) { activeLeft = left },
                                            color = when {
                                                isMatched -> EmeraldSuccess.copy(alpha = 0.2f)
                                                isActive -> VioletPrimary.copy(alpha = 0.35f)
                                                else -> MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(1.dp, if (isActive) CyanAccent else MaterialTheme.colorScheme.outline)
                                        ) {
                                            Text(left, fontFamily = JakartaFontFamily, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.titleSmall)
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rightShuffled.forEach { right ->
                                        val matchedKey = pairs.firstOrNull { it.second == right }?.first
                                        val isMatched = matchedKey != null && matchedPairs.contains(matchedKey)
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable(enabled = !answered && !isMatched && activeLeft != null) {
                                                    val expectedRight = pairs.firstOrNull { it.first == activeLeft }?.second
                                                    if (expectedRight == right) {
                                                        matchedPairs.add(activeLeft!!)
                                                        activeLeft = null
                                                    } else {
                                                        activeLeft = null
                                                    }
                                                },
                                            color = if (isMatched) EmeraldSuccess.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Text(right, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.titleSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        items(options.size) { idx ->
                            val opt = options[idx]
                            val isSelected = selectedOption == opt
                            val borderColor = when {
                                answered && opt == q.correctAnswer -> EmeraldSuccess
                                answered && isSelected && opt != q.correctAnswer -> RoseError
                                isSelected -> CyanAccent
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !answered) { selectedOption = opt }
                                    .testTag("quiz_option_$idx"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(if (isSelected || (answered && opt == q.correctAnswer)) 2.dp else 1.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (answered && opt == q.correctAnswer) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                    } else if (answered && isSelected && opt != q.correctAnswer) {
                                        Icon(Icons.Filled.Close, contentDescription = null, tint = RoseError)
                                    }
                                }
                            }
                        }
                    }
                }

                if (answered) {
                    item {
                        val boxColor = if (isCorrect) EmeraldSuccess else RoseError
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = boxColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, boxColor.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isCorrect) "إجابة صحيحة! أحسنت" else "إجابة غير دقيقة — الإجابة الصحيحة: ${q.correctAnswer}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = boxColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(q.explanationAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            // Bottom Submit / Next Button
            Button(
                onClick = {
                    if (!answered) {
                        val userAns = when (qType) {
                            QuestionType.WORD_ORDER -> selectedOrderWords.joinToString(" ")
                            QuestionType.MATCHING -> if (matchedPairs.size == pairs.size) q.correctAnswer else "مطابقة ناقصة"
                            else -> selectedOption
                        }
                        if (userAns.isBlank()) return@Button
                        val ok = userAns.trim().equals(q.correctAnswer.trim(), ignoreCase = true)
                        isCorrect = ok
                        answered = true
                        if (ok) {
                            score++
                        } else {
                            wrongLog.add(q to userAns)
                            onLogMistake(q, userAns)
                        }
                    } else {
                        if (currentIndex + 1 < questions.size) {
                            currentIndex++
                            answered = false
                            selectedOption = ""
                        } else {
                            finished = true
                            onQuizFinished(score, questions.size)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quiz_action_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White)
            ) {
                Text(
                    when {
                        !answered -> "تحقق من الإجابة"
                        currentIndex + 1 < questions.size -> "السؤال التالي"
                        else -> "عرض النتيجة النهائية"
                    }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
