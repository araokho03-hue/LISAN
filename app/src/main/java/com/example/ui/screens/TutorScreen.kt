package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.ChatMessageEntity
import com.example.data.model.LanguageCode
import com.example.data.model.TutorMode
import com.example.data.model.parseOptions
import com.example.data.voice.SpeechHelper
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.AudioPlayIconButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LisanTopBar
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoseError
import com.example.ui.theme.VioletPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TutorScreen(
    selectedLanguage: LanguageCode,
    currentMode: TutorMode,
    speechSpeed: Float,
    messages: List<ChatMessageEntity>,
    isSending: Boolean,
    speechHelper: SpeechHelper,
    onSelectLanguage: (LanguageCode) -> Unit,
    onSelectMode: (TutorMode) -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onSendMessage: (String) -> Unit,
    onSaveWord: (String) -> Unit,
    onClearChat: () -> Unit
) {
    val context = LocalContext.current
    val isListening by speechHelper.isListening.collectAsState()
    var input by remember { mutableStateOf("") }

    val audioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            speechHelper.startListening(selectedLanguage.bcp47) { spoken ->
                input = spoken
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "الأستاذ الذكي LISAN AI",
            subtitle = "${selectedLanguage.labelAr} • ${currentMode.titleAr}",
            actions = {
                IconButton(onClick = onClearChat, modifier = Modifier.testTag("tutor_clear_chat")) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "مسح المحادثة", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )

        // Compact header controls + AI Notice Banner
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AiNoticeBanner()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedLanguage == LanguageCode.EN,
                        onClick = { onSelectLanguage(LanguageCode.EN) },
                        label = { Text("English", fontFamily = JakartaFontFamily) }
                    )
                    FilterChip(
                        selected = selectedLanguage == LanguageCode.FR,
                        onClick = { onSelectLanguage(LanguageCode.FR) },
                        label = { Text("Français", fontFamily = JakartaFontFamily) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0.75f, 1.0f, 1.25f).forEach { spd ->
                        FilterChip(
                            selected = kotlin.math.abs(speechSpeed - spd) < 0.05f,
                            onClick = { onSpeedChanged(spd) },
                            label = { Text("${spd}x", fontFamily = JakartaFontFamily, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            // 6 Conversation Modes
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TutorMode.entries) { mode ->
                    val selected = mode == currentMode
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode.titleAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VioletPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("tutor_mode_${mode.key}")
                    )
                }
            }
        }

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_tutor_avatar),
                            contentDescription = "الأستاذ الذكي لِسَان",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(84.dp).clip(CircleShape)
                        )
                        EmptyStateCard(
                            icon = Icons.Filled.Mic,
                            title = currentMode.titleAr,
                            message = "${currentMode.subtitleAr}. اكتب جملتك أو اضغط على زر الميكروفون للتحدث."
                        )
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.isUser
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(0.88f),
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isUser) 18.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 18.dp
                            ),
                            color = if (isUser) VioletPrimary else MaterialTheme.colorScheme.surface,
                            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                if (!isUser) {
                                    if (msg.correctionTarget.isNotBlank()) {
                                        Surface(
                                            color = CyanAccent.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = msg.correctionTarget,
                                                fontFamily = JakartaFontFamily,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CyanAccent,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                    if (msg.explanationAr.isNotBlank()) {
                                        Text(
                                            text = "💡 ${msg.explanationAr}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    val words = msg.suggestedWordsSerialized.parseOptions()
                                    if (words.isNotEmpty()) {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            words.forEach { w ->
                                                AssistChip(
                                                    onClick = { onSaveWord(w) },
                                                    label = { Text(w, fontFamily = JakartaFontFamily, style = MaterialTheme.typography.labelSmall) },
                                                    leadingIcon = {
                                                        Icon(Icons.Filled.BookmarkAdd, contentDescription = "حفظ الكلمة", modifier = Modifier.size(16.dp))
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AudioPlayIconButton(
                                            onClick = {
                                                val spoken = msg.text.substringAfter('\n', msg.text)
                                                speechHelper.speak(spoken, selectedLanguage.bcp47, speechSpeed)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (isSending) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("الأستاذ الذكي يجهز الرد...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Composer Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        if (isListening) {
                            speechHelper.stopListening()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                speechHelper.startListening(selectedLanguage.bcp47) { spoken ->
                                    input = spoken
                                }
                            } else {
                                audioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier.testTag("tutor_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = "تسجيل صوتي",
                        tint = if (isListening) RoseError else CyanAccent
                    )
                }

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("اكتب أو تحدث مع الأستاذ...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).testTag("tutor_message_input")
                )

                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendMessage(input)
                            input = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(VioletPrimary)
                        .testTag("tutor_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "إرسال",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
