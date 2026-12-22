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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.AiConfigEntity
import com.example.data.model.AnnouncementEntity
import com.example.data.model.LessonEntity
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.VocabEntity
import com.example.ui.components.CefrBadge
import com.example.ui.components.LisanTopBar
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.VioletPrimary
import java.util.UUID

@Composable
fun AdminDashboardScreen(
    users: List<UserProfileEntity>,
    lessons: List<LessonEntity>,
    vocabList: List<VocabEntity>,
    questions: List<QuizQuestionEntity>,
    announcements: List<AnnouncementEntity>,
    aiConfig: AiConfigEntity,
    onSaveLesson: (LessonEntity) -> Unit,
    onDeleteLesson: (LessonEntity) -> Unit,
    onToggleLessonPublished: (LessonEntity) -> Unit,
    onSaveVocab: (VocabEntity) -> Unit,
    onDeleteVocab: (VocabEntity) -> Unit,
    onSaveQuestion: (QuizQuestionEntity) -> Unit,
    onDeleteQuestion: (QuizQuestionEntity) -> Unit,
    onSaveAnnouncement: (AnnouncementEntity) -> Unit,
    onDeleteAnnouncement: (AnnouncementEntity) -> Unit,
    onSaveAiConfig: (AiConfigEntity) -> Unit,
    onToggleUserPremium: (UserProfileEntity) -> Unit,
    onToggleUserRole: (UserProfileEntity) -> Unit,
    onBack: () -> Unit
) {
    val tabs = listOf("الإحصائيات", "الدروس", "المفردات", "الاختبارات", "المستخدمون", "الإشعارات", "إعدادات AI")
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddLessonDialog by remember { mutableStateOf(false) }
    var showAddVocabDialog by remember { mutableStateOf(false) }
    var showAddQuestionDialog by remember { mutableStateOf(false) }
    var showAddAnnDialog by remember { mutableStateOf(false) }

    if (showAddLessonDialog) {
        AddLessonDialog(
            onDismiss = { showAddLessonDialog = false },
            onSave = { lesson ->
                onSaveLesson(lesson)
                showAddLessonDialog = false
            }
        )
    }
    if (showAddVocabDialog) {
        AddVocabDialog(
            onDismiss = { showAddVocabDialog = false },
            onSave = { v ->
                onSaveVocab(v)
                showAddVocabDialog = false
            }
        )
    }
    if (showAddQuestionDialog) {
        AddQuestionDialog(
            onDismiss = { showAddQuestionDialog = false },
            onSave = { q ->
                onSaveQuestion(q)
                showAddQuestionDialog = false
            }
        )
    }
    if (showAddAnnDialog) {
        AddAnnouncementDialog(
            onDismiss = { showAddAnnDialog = false },
            onSave = { a ->
                onSaveAnnouncement(a)
                showAddAnnDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "لوحة التحكم الإدارية",
            subtitle = "إدارة حية تنعكس فوراً في التطبيق دون تحديث APK",
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs.size) { i ->
                FilterChip(
                    selected = selectedTab == i,
                    onClick = { selectedTab = i },
                    label = { Text(tabs[i]) },
                    modifier = Modifier.testTag("admin_tab_$i")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                // Dashboard Stats
                0 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminStatCard("المستخدمون", "${users.size}", CyanAccent, Modifier.weight(1f))
                                AdminStatCard("الدروس المنشورة", "${lessons.count { it.isPublished }}/${lessons.size}", EmeraldSuccess, Modifier.weight(1f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminStatCard("المفردات", "${vocabList.size}", VioletPrimary, Modifier.weight(1f))
                                AdminStatCard("أسئلة الاختبارات", "${questions.size}", GoldPremium, Modifier.weight(1f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminStatCard("مشتركو Premium", "${users.count { it.isPremium }}", GoldPremium, Modifier.weight(1f))
                                AdminStatCard("الإشعارات النشطة", "${announcements.count { it.isActive }}", CyanAccent, Modifier.weight(1f))
                            }
                        }
                    }
                    item {
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("ملاحظة معمارية", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = CyanAccent)
                                Text(
                                    text = "هذه اللوحة متصلة مباشرة بقاعدة البيانات المحلية (Room). أي درس أو كلمة أو سؤال أو إشعار تضيفه أو تخفيه هنا يظهر ويختفي فوراً لدى المتعلم.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Lessons CRUD
                1 -> {
                    item {
                        Button(
                            onClick = { showAddLessonDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_lesson_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  إضافة درس جديد")
                        }
                    }
                    items(lessons, key = { it.id }) { lesson ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (lesson.isPublished) EmeraldSuccess.copy(alpha = 0.4f) else RoseError.copy(alpha = 0.4f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(lesson.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CefrBadge(levelCode = "${lesson.languageCode.uppercase()} ${lesson.levelCode}")
                                        Text(
                                            text = if (lesson.isPublished) "منشور" else "مخفي",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (lesson.isPublished) EmeraldSuccess else RoseError
                                        )
                                    }
                                }
                                IconButton(onClick = { onToggleLessonPublished(lesson) }) {
                                    Icon(
                                        imageVector = if (lesson.isPublished) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = "إظهار أو إخفاء الدرس",
                                        tint = if (lesson.isPublished) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteLesson(lesson) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف الدرس", tint = RoseError)
                                }
                            }
                        }
                    }
                }

                // Vocab CRUD
                2 -> {
                    item {
                        Button(
                            onClick = { showAddVocabDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_vocab_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  إضافة مفردة جديدة")
                        }
                    }
                    items(vocabList, key = { it.id }) { v ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${v.term} — ${v.translationAr}", style = MaterialTheme.typography.titleSmall)
                                    Text("${v.languageCode.uppercase()} • ${v.levelCode}", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                                }
                                IconButton(onClick = { onDeleteVocab(v) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف المفردة", tint = RoseError)
                                }
                            }
                        }
                    }
                }

                // Questions CRUD
                3 -> {
                    item {
                        Button(
                            onClick = { showAddQuestionDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_question_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  إضافة سؤال اختبار")
                        }
                    }
                    items(questions, key = { it.id }) { q ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(q.promptAr, style = MaterialTheme.typography.titleSmall)
                                    Text("${q.languageCode.uppercase()} • ${q.levelCode} • ${q.type}", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                                }
                                IconButton(onClick = { onDeleteQuestion(q) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف السؤال", tint = RoseError)
                                }
                            }
                        }
                    }
                }

                // Users & Subscriptions
                4 -> {
                    items(users, key = { it.id }) { u ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column {
                                        Text(u.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    CefrBadge(levelCode = if (u.isAdmin) "مدير" else "متعلم")
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onToggleUserPremium(u) }, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = if (u.isPremium) GoldPremium else MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(if (u.isPremium) " إيقاف PRO" else " تفعيل PRO")
                                    }
                                    OutlinedButton(onClick = { onToggleUserRole(u) }, modifier = Modifier.weight(1f)) {
                                        Text(if (u.isAdmin) "تحويل لمتعلم" else "منح صلاحية مدير")
                                    }
                                }
                            }
                        }
                    }
                }

                // Announcements
                5 -> {
                    item {
                        Button(
                            onClick = { showAddAnnDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_announcement_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  إرسال إشعار جديد للتطبيق")
                        }
                    }
                    items(announcements, key = { it.id }) { ann ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ann.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(ann.bodyAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteAnnouncement(ann) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف الإشعار", tint = RoseError)
                                }
                            }
                        }
                    }
                }

                // AI Settings
                6 -> {
                    item {
                        AiSettingsPanel(config = aiConfig, onSave = onSaveAiConfig)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, fontFamily = JakartaFontFamily, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AiSettingsPanel(config: AiConfigEntity, onSave: (AiConfigEntity) -> Unit) {
    var persona by remember(config) { mutableStateOf(config.systemPersonaAr) }
    var dailyLimit by remember(config) { mutableStateOf(config.freeDailyMessagesLimit.toString()) }
    var autoExplain by remember(config) { mutableStateOf(config.autoExplainArabic) }
    var enabled by remember(config) { mutableStateOf(config.tutorEnabled) }

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("إعدادات الأستاذ الذكي LISAN AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = persona, onValueChange = { persona = it }, label = { Text("شخصية الأستاذ وتعليماته") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = dailyLimit, onValueChange = { dailyLimit = it }, label = { Text("حد الرسائل اليومي للباقة المجانية") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("شرح الأخطاء بالعربية تلقائياً")
                Switch(checked = autoExplain, onCheckedChange = { autoExplain = it })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("تفعيل الأستاذ الذكي")
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }
            Button(
                onClick = {
                    onSave(
                        config.copy(
                            systemPersonaAr = persona,
                            freeDailyMessagesLimit = dailyLimit.toIntOrNull() ?: 10,
                            autoExplainArabic = autoExplain,
                            tutorEnabled = enabled
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("حفظ إعدادات الأستاذ الذكي") }
        }
    }
}

@Composable
private fun AddLessonDialog(onDismiss: () -> Unit, onSave: (LessonEntity) -> Unit) {
    var titleAr by remember { mutableStateOf("") }
    var titleTarget by remember { mutableStateOf("") }
    var explanation by remember { mutableStateOf("") }
    var lang by remember { mutableStateOf("en") }
    var level by remember { mutableStateOf("A1") }
    var isPremium by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة درس جديد") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = lang == "en", onClick = { lang = "en" }, label = { Text("EN") })
                    FilterChip(selected = lang == "fr", onClick = { lang = "fr" }, label = { Text("FR") })
                    FilterChip(selected = isPremium, onClick = { isPremium = !isPremium }, label = { Text("PRO") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("A1", "A2", "B1", "B2").forEach { l ->
                        FilterChip(selected = level == l, onClick = { level = l }, label = { Text(l) })
                    }
                }
                OutlinedTextField(value = titleAr, onValueChange = { titleAr = it }, label = { Text("عنوان الدرس بالعربية") }, singleLine = true)
                OutlinedTextField(value = titleTarget, onValueChange = { titleTarget = it }, label = { Text("العنوان باللغة الهدف") }, singleLine = true)
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("الشرح") }, minLines = 2)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (titleAr.isNotBlank()) {
                    onSave(
                        LessonEntity(
                            id = "${lang}_${level.lowercase()}_${UUID.randomUUID().toString().take(5)}",
                            languageCode = lang,
                            levelCode = level,
                            unitTitleAr = "وحدة مضافة من الإدارة",
                            titleAr = titleAr.trim(),
                            titleTarget = titleTarget.trim().ifBlank { titleAr.trim() },
                            category = "conversation",
                            explanationAr = explanation.ifBlank { "شرح تعليمي مضاف عبر لوحة التحكم." },
                            examplesSerialized = "",
                            audioPhrase = titleTarget.ifBlank { titleAr },
                            isPremium = isPremium,
                            isPublished = true
                        )
                    )
                }
            }) { Text("حفظ ونشر") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun AddVocabDialog(onDismiss: () -> Unit, onSave: (VocabEntity) -> Unit) {
    var term by remember { mutableStateOf("") }
    var translation by remember { mutableStateOf("") }
    var lang by remember { mutableStateOf("en") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مفردة جديدة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = lang == "en", onClick = { lang = "en" }, label = { Text("EN") })
                    FilterChip(selected = lang == "fr", onClick = { lang = "fr" }, label = { Text("FR") })
                }
                OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("الكلمة") }, singleLine = true)
                OutlinedTextField(value = translation, onValueChange = { translation = it }, label = { Text("الترجمة العربية") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (term.isNotBlank() && translation.isNotBlank()) {
                    onSave(
                        VocabEntity(
                            id = "v_adm_${UUID.randomUUID().toString().take(6)}",
                            lessonId = "admin",
                            languageCode = lang,
                            levelCode = "A1",
                            term = term.trim(),
                            phonetic = "",
                            translationAr = translation.trim(),
                            exampleTarget = term.trim(),
                            exampleAr = translation.trim(),
                            isSaved = true
                        )
                    )
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun AddQuestionDialog(onDismiss: () -> Unit, onSave: (QuizQuestionEntity) -> Unit) {
    var prompt by remember { mutableStateOf("") }
    var correct by remember { mutableStateOf("") }
    var wrong1 by remember { mutableStateOf("") }
    var lang by remember { mutableStateOf("en") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة سؤال اختبار") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = lang == "en", onClick = { lang = "en" }, label = { Text("EN") })
                    FilterChip(selected = lang == "fr", onClick = { lang = "fr" }, label = { Text("FR") })
                }
                OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("نص السؤال بالعربية") })
                OutlinedTextField(value = correct, onValueChange = { correct = it }, label = { Text("الإجابة الصحيحة") }, singleLine = true)
                OutlinedTextField(value = wrong1, onValueChange = { wrong1 = it }, label = { Text("خيار خاطئ") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (prompt.isNotBlank() && correct.isNotBlank()) {
                    val opt = listOf(correct.trim(), wrong1.trim().ifBlank { "خيار آخر" }).joinToString("||")
                    onSave(
                        QuizQuestionEntity(
                            id = "q_adm_${UUID.randomUUID().toString().take(6)}",
                            lessonId = "${lang}_a1_1",
                            languageCode = lang,
                            levelCode = "A1",
                            type = "mcq",
                            promptAr = prompt.trim(),
                            optionsSerialized = opt,
                            correctAnswer = correct.trim(),
                            explanationAr = "سؤال مضاف من لوحة التحكم الإدارية."
                        )
                    )
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun AddAnnouncementDialog(onDismiss: () -> Unit, onSave: (AnnouncementEntity) -> Unit) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إرسال إشعار للتطبيق") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") }, singleLine = true)
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("الرسالة") }, minLines = 2)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank() && body.isNotBlank()) {
                    onSave(
                        AnnouncementEntity(
                            id = "ann_${UUID.randomUUID().toString().take(6)}",
                            titleAr = title.trim(),
                            bodyAr = body.trim(),
                            isActive = true
                        )
                    )
                }
            }) { Text("إرسال الآن") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
