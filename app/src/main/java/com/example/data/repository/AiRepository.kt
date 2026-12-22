package com.example.data.repository

import com.example.data.model.CefrLevel
import com.example.data.model.LanguageCode
import com.example.data.model.TutorMode
import kotlinx.coroutines.delay

data class TutorAiReply(
    val replyText: String,
    val correctionTarget: String = "",
    val explanationAr: String = "",
    val suggestedWords: List<String> = emptyList(),
    val isPlaceholderSample: Boolean = true
)

data class SmartTranslationResult(
    val translatedText: String,
    val phoneticGuide: String,
    val usageNoteAr: String,
    val exampleSentence: String,
    val isPlaceholderSample: Boolean = true
)

interface AiRepository {
    val isUsingPlaceholder: Boolean

    suspend fun chatWithTutor(
        userMessage: String,
        mode: TutorMode,
        language: LanguageCode,
        level: CefrLevel
    ): TutorAiReply

    suspend fun translateSmart(
        inputText: String,
        sourceIsArabic: Boolean,
        targetLanguage: LanguageCode
    ): SmartTranslationResult
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Always flags responses clearly as sample demonstrations so the UI displays
 * the required notice that live Gemini AI requires Firebase AI Logic.
 */
class PlaceholderAiRepository : AiRepository {
    override val isUsingPlaceholder: Boolean = true

    override suspend fun chatWithTutor(
        userMessage: String,
        mode: TutorMode,
        language: LanguageCode,
        level: CefrLevel
    ): TutorAiReply {
        delay(350)
        val isEn = language == LanguageCode.EN
        val samplePrefix = "[رد تجريبي — يتطلب Firebase AI Logic]\n"

        return when (mode) {
            TutorMode.BEGINNER -> if (isEn) {
                TutorAiReply(
                    replyText = "${samplePrefix}Great job! Let's keep it simple (${level.code}): \"I like learning English every day.\"",
                    correctionTarget = "Try saying: \"Hello, I am learning English.\"",
                    explanationAr = "في وضع المبتدئ نستخدم جملاً قصيرة وواضحة بزمن المضارع البسيط لبناء الثقة.",
                    suggestedWords = listOf("learning", "every day", "simple")
                )
            } else {
                TutorAiReply(
                    replyText = "${samplePrefix}Très bien ! Restons simples (${level.code}) : « J'aime apprendre le français chaque jour. »",
                    correctionTarget = "Essayez : « Bonjour, j'apprends le français. »",
                    explanationAr = "في وضع المبتدئ نبدأ بتعابير يومية بسيطة مع نطق واضح وبطيء.",
                    suggestedWords = listOf("apprendre", "chaque jour", "bonjour")
                )
            }

            TutorMode.CORRECTION -> if (isEn) {
                TutorAiReply(
                    replyText = "${samplePrefix}Thanks for writing: \"$userMessage\". Here is a smoother way to express it in English:",
                    correctionTarget = "Suggested: \"${userMessage.trim().replaceFirstChar { it.uppercase() }}.\" (Check verb tense & articles.)",
                    explanationAr = "للحصول على تصحيح لغوي حي ومخصص لجملتك الفعلية، فعّل خدمة Firebase AI Logic. كملاحظة عامة: احرص على مطابقة الفاعل مع الفعل واستخدام أدوات التعريف (a / the).",
                    suggestedWords = listOf("actually", "however", "improve")
                )
            } else {
                TutorAiReply(
                    replyText = "${samplePrefix}Merci pour votre phrase : « $userMessage ». Voici une piste d'amélioration :",
                    correctionTarget = "Proposition : vérifiez l'accord du genre (masculin / féminin) et la conjugaison.",
                    explanationAr = "للحصول على تصحيح فوري دقيق لجملتك الفرنسية، فعّل Firebase AI Logic. تذكّر دائماً مطابقة الصفة مع الاسم في التذكير والتأنيث والعدد.",
                    suggestedWords = listOf("cependant", "améliorer", "accord")
                )
            }

            TutorMode.PRONUNCIATION -> if (isEn) {
                TutorAiReply(
                    replyText = "${samplePrefix}Repeat after me slowly using the audio button:\n\"Could you please repeat that a little slower?\"",
                    correctionTarget = "Focus on: /kʊd juː pliːz rɪˈpiːt ðæt/",
                    explanationAr = "انتبه لصوت (th) في كلمة that، وحاول تقليل السرعة إلى 0.7x أولاً ثم ارفعها إلى 1.0x.",
                    suggestedWords = listOf("repeat", "slower", "pronounce")
                )
            } else {
                TutorAiReply(
                    replyText = "${samplePrefix}Répétez cette phrase avec l'audio :\n« Pourriez-vous répéter un peu plus lentement ? »",
                    correctionTarget = "Attention au son /ʁ/ et aux nasales (un, lentement).",
                    explanationAr = "استمع للجملة بالسرعة البطيئة أولاً وراقب نطق الحروف الأنفية في الفرنسية.",
                    suggestedWords = listOf("répéter", "lentement", "écouter")
                )
            }

            TutorMode.TRAVEL -> if (isEn) {
                TutorAiReply(
                    replyText = "${samplePrefix}Welcome to the airport! May I see your passport and boarding pass, please?",
                    correctionTarget = "Reply idea: \"Here you go. Where is gate B12?\"",
                    explanationAr = "في مواقف السفر والمطاعم استخدم عبارات التهذيب مثل Could I... وExcuse me دائماً.",
                    suggestedWords = listOf("boarding pass", "passport", "gate")
                )
            } else {
                TutorAiReply(
                    replyText = "${samplePrefix}Bienvenue à l'hôtel ! Avez-vous une réservation au nom de votre famille ?",
                    correctionTarget = "Réponse utile : « Oui, j'ai réservé une chambre pour deux nuits. »",
                    explanationAr = "في الفنادق والمطاعم الفرنسية ابدأ دائماً بـ Bonjour ثم s'il vous plaît.",
                    suggestedWords = listOf("réservation", "chambre", "nuit")
                )
            }

            TutorMode.ORAL_EXAM -> if (isEn) {
                TutorAiReply(
                    replyText = "${samplePrefix}Oral Check (${level.code}): Tell me about a memorable goal you achieved this year and why it mattered to you.",
                    correctionTarget = "Tip: Organize your answer into Situation → Action → Result.",
                    explanationAr = "استخدم الميكروفون للتدرب على الإجابة بصوت عالٍ. للتقييم الشفهي الحي بالذكاء الاصطناعي فعّل Firebase AI Logic.",
                    suggestedWords = listOf("memorable", "achieve", "experience")
                )
            } else {
                TutorAiReply(
                    replyText = "${samplePrefix}Examen oral (${level.code}) : Parlez-moi d'un voyage ou d'un projet qui vous a particulièrement marqué.",
                    correctionTarget = "Astuce : utilisez « d'abord », « ensuite » et « enfin ».",
                    explanationAr = "رتّب إجابتك باستخدام روابط زمنية واضحة لرفع سلاسة حديثك الشفهي.",
                    suggestedWords = listOf("d'abord", "ensuite", "enfin")
                )
            }

            TutorMode.DAILY -> if (isEn) {
                TutorAiReply(
                    replyText = "${samplePrefix}That sounds interesting! What do you usually enjoy doing in your free time after studying?",
                    correctionTarget = "Try replying with: \"In my free time, I usually...\"",
                    explanationAr = "استمر في كتابة أو نطق جمل كاملة لتطوير طلاقتك اليومية.",
                    suggestedWords = listOf("usually", "free time", "enjoy")
                )
            } else {
                TutorAiReply(
                    replyText = "${samplePrefix}C'est très intéressant ! Que faites-vous d'habitude pendant votre temps libre ?",
                    correctionTarget = "Essayez : « Pendant mon temps libre, j'aime... »",
                    explanationAr = "في المحادثة اليومية استخدم d'habitude للتعبير عن العادات المتكررة.",
                    suggestedWords = listOf("temps libre", "d'habitude", "passionnant")
                )
            }
        }
    }

    override suspend fun translateSmart(
        inputText: String,
        sourceIsArabic: Boolean,
        targetLanguage: LanguageCode
    ): SmartTranslationResult {
        delay(250)
        val clean = inputText.trim()
        val dictionary = mapOf(
            "مرحباً" to ("Hello" to "Bonjour"),
            "شكراً" to ("Thank you" to "Merci"),
            "كيف حالك" to ("How are you?" to "Comment ça va ?"),
            "أريد قهوة من فضلك" to ("I would like a coffee, please." to "Je voudrais un café, s'il vous plaît."),
            "أين المحطة" to ("Where is the station?" to "Où est la gare ?"),
            "صباح الخير" to ("Good morning" to "Bonjour"),
            "إلى اللقاء" to ("See you later" to "À bientôt"),
            "hello" to ("مرحباً / أهلاً" to "مرحباً"),
            "thank you" to ("شكراً لك" to "شكراً لك"),
            "bonjour" to ("مرحباً / صباح الخير" to "مرحباً / صباح الخير"),
            "merci" to ("شكراً" to "شكراً"),
            "confidence" to ("الثقة بالنفس" to "الثقة بالنفس"),
            "journey" to ("رحلة" to "رحلة")
        )

        val match = dictionary[clean.lowercase()]
        val translated = when {
            match != null && sourceIsArabic -> if (targetLanguage == LanguageCode.EN) match.first else match.second
            match != null && !sourceIsArabic -> match.first
            sourceIsArabic && targetLanguage == LanguageCode.EN -> "[نموذج ترجمة] \"$clean\" → يتطلب Firebase AI Logic للترجمة السياقية الكاملة."
            sourceIsArabic && targetLanguage == LanguageCode.FR -> "[نموذج ترجمة] \"$clean\" → يتطلب Firebase AI Logic للترجمة السياقية الكاملة."
            else -> "[نموذج ترجمة] \"$clean\" → يتطلب Firebase AI Logic للترجمة الحية الدقيقة."
        }

        val sampleEx = when {
            match != null && targetLanguage == LanguageCode.EN -> "Use it naturally: \"${match.first}\""
            match != null && targetLanguage == LanguageCode.FR -> "Usage courant : « ${match.second} »"
            else -> "ملاحظة: فعّل Firebase AI Logic للحصول على ترجمة فورية لأي نص حر."
        }

        return SmartTranslationResult(
            translatedText = translated,
            phoneticGuide = if (targetLanguage == LanguageCode.EN) "دليل النطق: استخدم زر الاستماع لسماع اللفظ" else "Guide phonétique : appuyez sur écouter",
            usageNoteAr = if (match != null) "ترجمة من القاموس المحلي التوضيحي. للحصول على تحليل سياقي ونحوي ذكي لأي جملة، فعّل Firebase AI Logic." else "الترجمة الحية للنصوص الحرة تتطلب Firebase AI Logic. هذه معاينة توضيحية فقط.",
            exampleSentence = sampleEx,
            isPlaceholderSample = true
        )
    }
}
