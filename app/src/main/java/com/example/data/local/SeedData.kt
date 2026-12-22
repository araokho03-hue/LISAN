package com.example.data.local

import com.example.data.model.AiConfigEntity
import com.example.data.model.AnnouncementEntity
import com.example.data.model.DailyChallengeEntity
import com.example.data.model.LeaderboardEntryEntity
import com.example.data.model.LessonEntity
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.VocabEntity

object SeedData {

    val defaultUser = UserProfileEntity(
        id = "user_default",
        name = "أحمد المنصور",
        email = "learner@lisan.app",
        passwordHash = "lisan_demo",
        activeLanguage = "en",
        englishLevel = "A1",
        frenchLevel = "A1",
        xp = 240,
        streakDays = 5,
        lastActiveDate = "2026-12-21",
        lastLessonId = "en_a1_1",
        placementCompleted = false,
        isPremium = false,
        isAdmin = true,
        speechSpeed = 1.0f,
        darkMode = true,
        isActiveSession = true
    )

    val lessons: List<LessonEntity> = listOf(
        // ==================== ENGLISH A1 ====================
        LessonEntity(
            id = "en_a1_1",
            languageCode = "en",
            levelCode = "A1",
            unitTitleAr = "الوحدة الأولى: التحية والتعريف",
            titleAr = "التحيات وتقديم نفسك بثقة",
            titleTarget = "Greetings & Introductions",
            category = "conversation",
            explanationAr = "في اللغة الإنجليزية نستخدم Hello للمواقف الرسمية والودية، وHi مع الأصدقاء. لتقديم نفسك قل My name is أو I am متبوعاً باسمك. عند السؤال عن الحال استخدم How are you? ويمكن الرد بـ I'm fine, thank you.",
            grammarFormula = "Subject + am/is/are + Name / Feeling",
            examplesSerialized = "Hello, my name is Omar.||هيلو ماي نيم إز عمر||مرحباً، اسمي عمر.;;Nice to meet you!||نايس تو ميت يو||سُعدت بلقائك!;;How are you doing today?||هاو آر يو دوينج توداي||كيف حالك اليوم؟",
            audioPhrase = "Hello, my name is Omar. Nice to meet you! How are you doing today?",
            durationMinutes = 7,
            xpReward = 40,
            orderIndex = 1,
            isCompleted = true,
            isDownloaded = true,
            bestScorePercent = 100
        ),
        LessonEntity(
            id = "en_a1_2",
            languageCode = "en",
            levelCode = "A1",
            unitTitleAr = "الوحدة الأولى: التحية والتعريف",
            titleAr = "فعل الكينونة (to be)",
            titleTarget = "Verb To Be Essentials",
            category = "grammar",
            explanationAr = "فعل الكينونة (am / is / are) هو أهم فعل في الإنجليزية. نستخدم am مع I، وis مع he/she/it، وare مع you/we/they. للنفي نضيف not مباشرة بعد الفعل، وللسؤال نضع الفعل قبل الفاعل.",
            grammarFormula = "I am | He/She/It is | You/We/They are",
            examplesSerialized = "I am a student.||آي آم أ ستيودنت||أنا طالب.;;She is very kind.||شي إز فيري كايند||هي لطيفة جداً.;;Are they ready?||آر ذي ريدي||هل هم مستعدون؟",
            audioPhrase = "I am a student. She is very kind. Are they ready?",
            durationMinutes = 10,
            xpReward = 50,
            orderIndex = 2
        ),
        LessonEntity(
            id = "en_a1_3",
            languageCode = "en",
            levelCode = "A1",
            unitTitleAr = "الوحدة الثانية: الحياة اليومية",
            titleAr = "الاستماع: في المقهى",
            titleTarget = "Listening: At the Café",
            category = "listening",
            explanationAr = "للطلب بأدب في المقهى أو المطعم نستخدم عبارة I would like... أو Can I have...؟ ونتبعها بكلمة please ليكون الطلب مهذباً وطبيعياً.",
            grammarFormula = "Can I have + [item], please?",
            examplesSerialized = "Can I have a coffee, please?||كان آي هاف أ كوفي بليز||هل يمكنني الحصول على قهوة من فضلك؟;;How much is it?||هاو ماتش إز إت||كم سعره؟;;Keep the change.||كيب ذا تشينج||احتفظ بالباقي.",
            audioPhrase = "Can I have a cup of coffee and a croissant, please? How much is it?",
            durationMinutes = 8,
            xpReward = 45,
            orderIndex = 3
        ),
        // ==================== ENGLISH A2 ====================
        LessonEntity(
            id = "en_a2_1",
            languageCode = "en",
            levelCode = "A2",
            unitTitleAr = "الوحدة الأولى: الماضي والسفر",
            titleAr = "الماضي البسيط والأحداث السابقة",
            titleTarget = "Past Simple Storytelling",
            category = "grammar",
            explanationAr = "نستخدم الماضي البسيط للتعبير عن حدث انتهى في وقت محدد في الماضي. الأفعال المنتظمة نضيف لها -ed مثل visited، أما الأفعال الشاذة فلها صيغة خاصة مثل go → went وbuy → bought.",
            grammarFormula = "Subject + Verb-ed / Irregular Past + Time",
            examplesSerialized = "We visited London last summer.||وي فيزتد لندن لاست سمر||زرنا لندن الصيف الماضي.;;I bought a new book.||آي بوت أ نيو بوك||اشتريت كتاباً جديداً.;;Did you enjoy the trip?||ديد يو إنجوي ذا تريب||هل استمتعت بالرحلة؟",
            audioPhrase = "We visited London last summer and I bought a fascinating book.",
            durationMinutes = 12,
            xpReward = 60,
            orderIndex = 1
        ),
        LessonEntity(
            id = "en_a2_2",
            languageCode = "en",
            levelCode = "A2",
            unitTitleAr = "الوحدة الثانية: التسوق والاتجاهات",
            titleAr = "السؤال عن الطريق والمواصلات",
            titleTarget = "Asking for Directions",
            category = "conversation",
            explanationAr = "عند البحث عن مكان نبدأ بـ Excuse me للفت الانتباه بلطف، ثم نستخدم Where is...? أو Could you tell me how to get to...? وتساعدك عبارات Go straight وTurn left/right على فهم الإرشادات.",
            grammarFormula = "Excuse me, how do I get to the [place]?",
            examplesSerialized = "Turn right at the corner.||تيرن رايت آت ذا كورنر||انعطف يميناً عند الزاوية.;;The station is opposite the bank.||ذا ستيشن إز أوبوزيت ذا بانك||المحطة مقابل البنك.",
            audioPhrase = "Excuse me, go straight and turn right at the corner. The station is opposite the bank.",
            durationMinutes = 9,
            xpReward = 55,
            orderIndex = 2
        ),
        // ==================== ENGLISH B1 ====================
        LessonEntity(
            id = "en_b1_1",
            languageCode = "en",
            levelCode = "B1",
            unitTitleAr = "الوحدة الأولى: التعبير عن الآراء",
            titleAr = "المضارع التام للتجارب الحياتية",
            titleTarget = "Present Perfect & Experiences",
            category = "grammar",
            explanationAr = "نستخدم المضارع التام (have/has + V3) للحديث عن تجارب حياتية دون تحديد وقت دقيق، أو أحداث ما زال أثرها مستمراً حتى الآن مثل I have lived here for 5 years.",
            grammarFormula = "Subject + have/has + Past Participle (V3)",
            examplesSerialized = "I have never tried sushi.||آي هاف نيفر ترايد سوشي||لم يسبق لي تجربة السوشي.;;She has worked here since 2022.||شي هاز وركد هير سينس 2022||إنها تعمل هنا منذ 2022.",
            audioPhrase = "I have never tried sushi, but she has worked at that restaurant since 2022.",
            durationMinutes = 14,
            xpReward = 70,
            orderIndex = 1
        ),
        // ==================== ENGLISH B2 ====================
        LessonEntity(
            id = "en_b2_1",
            languageCode = "en",
            levelCode = "B2",
            unitTitleAr = "الوحدة الأولى: النقاشات الاحترافية",
            titleAr = "الشرط الثاني والثالث للتفكير النقدي",
            titleTarget = "Hypothetical Conditionals",
            category = "grammar",
            explanationAr = "يُستخدم الشرط الثاني للخيال أو المواقف غير المحتملة في الحاضر: If + past, would + verb. ويُستخدم الشرط الثالث للتخيل حول الماضي: If + had + V3, would have + V3.",
            grammarFormula = "If + Past Simple, would + Base Verb",
            examplesSerialized = "If I had more time, I would learn French.||إف آي هاد مور تايم آي وود ليرن فرنش||لو كان لدي وقت أكثر لتعلمت الفرنسية.",
            audioPhrase = "If I had more free time, I would definitely learn another language fluently.",
            durationMinutes = 15,
            xpReward = 80,
            orderIndex = 1,
            isPremium = true
        ),
        // ==================== ENGLISH C1 ====================
        LessonEntity(
            id = "en_c1_1",
            languageCode = "en",
            levelCode = "C1",
            unitTitleAr = "الوحدة الأولى: الأسلوب الأكاديمي",
            titleAr = "الربط المتقدم وبناء الحجج",
            titleTarget = "Nuanced Discourse & Cohesion",
            category = "vocabulary",
            explanationAr = "في المستوى المتقدم نستبدل كلمات الربط البسيطة مثل but وbecause بتعابير دقيقة مثل Nevertheless وAlbeit وConsequently لإضفاء طابع أكاديمي واحترافي على كتابتك وحديثك.",
            grammarFormula = "Nevertheless, + Clause | Albeit + Adjective/Phrase",
            examplesSerialized = "The plan was risky; nevertheless, it succeeded.||ذا بلان واز ريسكي نيفرذلس إت سكسيدد||كانت الخطة محفوفة بالمخاطر؛ ومع ذلك نجحت.",
            audioPhrase = "The proposal was ambitious; nevertheless, the team executed it with remarkable precision.",
            durationMinutes = 16,
            xpReward = 90,
            orderIndex = 1,
            isPremium = true
        ),
        // ==================== ENGLISH C2 ====================
        LessonEntity(
            id = "en_c2_1",
            languageCode = "en",
            levelCode = "C2",
            unitTitleAr = "الوحدة الأولى: الإتقان البلاغي",
            titleAr = "القلب النحوي والتأكيد البلاغي",
            titleTarget = "Rhetorical Inversion & Mastery",
            category = "grammar",
            explanationAr = "عند بدء الجملة بظرف نفي للتأكيد البلاغي مثل Not only أو Seldom أو Under no circumstances، نعكس ترتيب الفعل المساعد مع الفاعل كما في صيغة السؤال.",
            grammarFormula = "Negative Adverb + Auxiliary + Subject + Main Verb",
            examplesSerialized = "Seldom have I witnessed such dedication.||سيلدم هاف آي ويتنست ساتش ديديكيشن||نادراً ما شهدت مثل هذا التفاني.",
            audioPhrase = "Seldom have I witnessed such dedication and intellectual curiosity in a single classroom.",
            durationMinutes = 18,
            xpReward = 110,
            orderIndex = 1,
            isPremium = true
        ),

        // ==================== FRENCH A1 ====================
        LessonEntity(
            id = "fr_a1_1",
            languageCode = "fr",
            levelCode = "A1",
            unitTitleAr = "الوحدة الأولى: التحية بالفرنسية",
            titleAr = "التحيات والتعارف (Bonjour)",
            titleTarget = "Salutations et présentations",
            category = "conversation",
            explanationAr = "تُستخدم Bonjour للتحية طوال النهار بشكل مهذب، وSalut بين الأصدقاء. لتقديم نفسك قل Je m'appelle متبوعاً باسمك. وللسؤال عن الحال نستخدم Comment ça va ? أو Comment allez-vous ?",
            grammarFormula = "Je m'appelle + [Prénom] | Enchanté(e)",
            examplesSerialized = "Bonjour, je m'appelle Sara.||بونجور جو مابيل سارة||مرحباً، اسمي سارة.;;Enchanté de vous rencontrer.||أونشانتي دو فو رونكونتري||سعيد بلقائكم.;;Comment ça va ?||كومو سا فا||كيف الحال؟",
            audioPhrase = "Bonjour, je m'appelle Sara. Enchanté de vous rencontrer. Comment ça va?",
            durationMinutes = 8,
            xpReward = 40,
            orderIndex = 1,
            isDownloaded = true
        ),
        LessonEntity(
            id = "fr_a1_2",
            languageCode = "fr",
            levelCode = "A1",
            unitTitleAr = "الوحدة الأولى: التحية بالفرنسية",
            titleAr = "فعل الكينونة (être) والمذكّر/المؤنث",
            titleTarget = "Le verbe être et les accords",
            category = "grammar",
            explanationAr = "فعل être هو أساس بناء الجملة الفرنسية: Je suis (أنا أكون)، Tu es (أنت)، Il/Elle est (هو/هي)، Nous sommes (نحن)، Vous êtes (أنتم/حضرتك)، Ils/Elles sont (هم/هن).",
            grammarFormula = "Je suis | Tu es | Il/Elle est | Nous sommes",
            examplesSerialized = "Je suis étudiant.||جو سوي إيتوديون||أنا طالب.;;Elle est française.||إيل إي فرونسيز||هي فرنسية.;;Nous sommes prêts.||نو سوم بريه||نحن مستعدون.",
            audioPhrase = "Je suis étudiant. Elle est française. Nous sommes prêts.",
            durationMinutes = 10,
            xpReward = 50,
            orderIndex = 2
        ),
        LessonEntity(
            id = "fr_a1_3",
            languageCode = "fr",
            levelCode = "A1",
            unitTitleAr = "الوحدة الثانية: في باريس",
            titleAr = "الاستماع: طلب قهوة وكرواسان",
            titleTarget = "Écoute: Au café parisien",
            category = "listening",
            explanationAr = "في المقاهي الفرنسية تُعد عبارة Je voudrais... أكثر تهذيباً من Je veux. أضف دائماً s'il vous plaît في نهاية الطلب وmerci عند الاستلام.",
            grammarFormula = "Je voudrais un/une + [nom], s'il vous plaît.",
            examplesSerialized = "Je voudrais un café, s'il vous plaît.||جو فودريه آن كافيه سيل فو بليه||أريد قهوة من فضلك.;;L'addition, s'il vous plaît.||لاديسيون سيل فو بليه||الحساب من فضلك.",
            audioPhrase = "Bonjour, je voudrais un café et un croissant, s'il vous plaît. L'addition, merci!",
            durationMinutes = 8,
            xpReward = 45,
            orderIndex = 3
        ),
        // ==================== FRENCH A2 ====================
        LessonEntity(
            id = "fr_a2_1",
            languageCode = "fr",
            levelCode = "A2",
            unitTitleAr = "الوحدة الأولى: الماضي القريب والمركب",
            titleAr = "الماضي المركب (Passé composé)",
            titleTarget = "Raconter au passé composé",
            category = "grammar",
            explanationAr = "يُستخدم Passé composé لسرد أحداث منتهية في الماضي ويتكوّن من الفعل المساعد avoir أو être في المضارع + اسم المفعول (participe passé).",
            grammarFormula = "Sujet + avoir/être + Participe passé",
            examplesSerialized = "J'ai visité Paris hier.||جيه فيزيتي باري إيير||زرت باريس أمس.;;Nous sommes arrivés tôt.||نو سوم أريفي تو||وصلنا باكراً.",
            audioPhrase = "J'ai visité Paris hier et nous sommes arrivés très tôt à la gare.",
            durationMinutes = 12,
            xpReward = 60,
            orderIndex = 1
        ),
        // ==================== FRENCH B1 ====================
        LessonEntity(
            id = "fr_b1_1",
            languageCode = "fr",
            levelCode = "B1",
            unitTitleAr = "الوحدة الأولى: السفر والعمل",
            titleAr = "التعبير عن الرأي والفرضية",
            titleTarget = "Exprimer son opinion",
            category = "conversation",
            explanationAr = "لتعبر عن رأيك بوضوح بالفرنسية استخدم عبارات À mon avis (في رأيي)، Je pense que (أعتقد أن)، وEn revanche (في المقابل) للمقارنة.",
            grammarFormula = "À mon avis, + phrase | Je pense que + indicatif",
            examplesSerialized = "À mon avis, ce projet est excellent.||آ مون آفي سو بروجيه إي إكسيلون||في رأيي، هذا المشروع ممتاز.",
            audioPhrase = "À mon avis, apprendre le français ouvre de magnifiques opportunités professionnelles.",
            durationMinutes = 13,
            xpReward = 70,
            orderIndex = 1
        ),
        // ==================== FRENCH B2 ====================
        LessonEntity(
            id = "fr_b2_1",
            languageCode = "fr",
            levelCode = "B2",
            unitTitleAr = "الوحدة الأولى: الصيغة الشرطية والالتزام",
            titleAr = "صيغة المنصوب (Subjonctif présent)",
            titleTarget = "Maîtriser le subjonctif",
            category = "grammar",
            explanationAr = "يُستعمل Subjonctif بعد تعابير الضرورة والرغبة والشك مثل Il faut que (يجب أن) وJe souhaite que (أتمنى أن) وBien que (على الرغم من).",
            grammarFormula = "Il faut que + Sujet + Verbe (subjonctif)",
            examplesSerialized = "Il faut que tu finisses avant midi.||إيل فو كو تو فينيس أفون ميدي||يجب أن تنتهي قبل الظهيرة.",
            audioPhrase = "Il faut que nous comprenions la culture pour vraiment maîtriser la langue.",
            durationMinutes = 15,
            xpReward = 80,
            orderIndex = 1,
            isPremium = true
        ),
        // ==================== FRENCH C1 ====================
        LessonEntity(
            id = "fr_c1_1",
            languageCode = "fr",
            levelCode = "C1",
            unitTitleAr = "الوحدة الأولى: الحجاج المتقدم",
            titleAr = "الروابط المنطقية والأسلوبية",
            titleTarget = "Connecteurs logiques avancés",
            category = "vocabulary",
            explanationAr = "يعتمد الخطاب الفرنسي الراقي على روابط دقيقة مثل Néanmoins (مع ذلك)، Par conséquent (وبناءً عليه)، وEn outre (علاوة على ذلك) لتنظيم الأفكار بسلاسة.",
            grammarFormula = "Néanmoins, ... | En outre, ... | Par conséquent, ...",
            examplesSerialized = "Les résultats sont prometteurs ; néanmoins, il reste du travail.||لي ريزولتا سون بروميتور نيآنموان إيل ريست دو ترافال||النتائج واعدة؛ ومع ذلك لا يزال هناك عمل.",
            audioPhrase = "Les résultats initiaux sont prometteurs; néanmoins, une analyse approfondie demeure indispensable.",
            durationMinutes = 16,
            xpReward = 90,
            orderIndex = 1,
            isPremium = true
        ),
        // ==================== FRENCH C2 ====================
        LessonEntity(
            id = "fr_c2_1",
            languageCode = "fr",
            levelCode = "C2",
            unitTitleAr = "الوحدة الأولى: الإتقان الأدبي",
            titleAr = "الإيحاءات الثقافية والأسلوب الرفيع",
            titleTarget = "Subtilités stylistiques et maîtrise",
            category = "conversation",
            explanationAr = "يميز مستوى C2 القدرة على استخدام التلميحات البلاغية والتراكيب الأدبية مثل Quand bien même وتكييف النبرة بدقة بين الخطاب الدبلوماسي والحوار اليومي العفوي.",
            grammarFormula = "Quand bien même + Conditionnel",
            examplesSerialized = "Quand bien même il refuserait, nous continuerions.||كون بيان ميم إيل روفوزريه نو كونتينوريون||حتى لو رفض، فسنواصل.",
            audioPhrase = "Quand bien même les circonstances changeraient, notre détermination resterait inébranlable.",
            durationMinutes = 18,
            xpReward = 110,
            orderIndex = 1,
            isPremium = true
        )
    )

    val vocabulary: List<VocabEntity> = listOf(
        // English
        VocabEntity("v_en_1", "en_a1_1", "en", "A1", "Welcome", "/ˈwelkəm/", "أهلاً وسهلاً", "Welcome to LISAN!", "أهلاً بك في لِسَان!", "تحيات", isSaved = true, masteryLevel = 2),
        VocabEntity("v_en_2", "en_a1_1", "en", "A1", "Confidence", "/ˈkɒnfɪdəns/", "الثقة", "Speak with confidence every day.", "تحدث بثقة كل يوم.", "حياة يومية", isSaved = true, masteryLevel = 1),
        VocabEntity("v_en_3", "en_a1_1", "en", "A1", "Morning", "/ˈmɔːrnɪŋ/", "الصباح", "Good morning, friend!", "صباح الخير يا صديقي!", "تحيات", masteryLevel = 3),
        VocabEntity("v_en_4", "en_a1_2", "en", "A1", "Student", "/ˈstuːdnt/", "طالب", "She is a brilliant student.", "إنها طالبة متميزة.", "تعليم"),
        VocabEntity("v_en_5", "en_a1_3", "en", "A1", "Coffee", "/ˈkɒfi/", "قهوة", "A hot coffee, please.", "قهوة ساخنة من فضلك.", "مقهى"),
        VocabEntity("v_en_6", "en_a1_3", "en", "A1", "Receipt", "/rɪˈsiːt/", "فاتورة / إيصال", "Could I get the receipt?", "هل يمكنني الحصول على الإيصال؟", "تسوق", wrongCount = 1),
        VocabEntity("v_en_7", "en_a2_1", "en", "A2", "Journey", "/ˈdʒɜːrni/", "رحلة", "Every language is a journey.", "كل لغة هي رحلة.", "سفر"),
        VocabEntity("v_en_8", "en_a2_2", "en", "A2", "Opposite", "/ˈɒpəzɪt/", "مقابل", "The café is opposite the park.", "المقهى مقابل الحديقة.", "اتجاهات"),
        VocabEntity("v_en_9", "en_b1_1", "en", "B1", "Experience", "/ɪkˈspɪəriəns/", "تجربة / خبرة", "Travel brings rich experience.", "السفر يمنح خبرة غنية.", "عمل"),
        VocabEntity("v_en_10", "en_b2_1", "en", "B2", "Nevertheless", "/ˌnevərðəˈles/", "ومع ذلك", "It rained; nevertheless, we hiked.", "أمطرت، ومع ذلك تنزهنا.", "أكاديمي"),
        VocabEntity("v_en_11", "en_c1_1", "en", "C1", "Articulate", "/ɑːrˈtɪkjuleɪt/", "فصيح / يعبّر بوضوح", "She gave an articulate presentation.", "قدّمت عرضاً فصيحاً وواضحاً.", "أكاديمي"),
        VocabEntity("v_en_12", "en_c2_1", "en", "C2", "Eloquent", "/ˈeləkwənt/", "بليغ", "His eloquent speech inspired everyone.", "خطابه البليغ ألهم الجميع.", "بلاغة"),

        // French
        VocabEntity("v_fr_1", "fr_a1_1", "fr", "A1", "Bonjour", "/bɔ̃.ʒuʁ/", "مرحباً / صباح الخير", "Bonjour à tous !", "مرحباً بالجميع!", "تحيات", isSaved = true, masteryLevel = 2),
        VocabEntity("v_fr_2", "fr_a1_1", "fr", "A1", "Merci beaucoup", "/mɛʁ.si bo.ku/", "شكراً جزيلاً", "Merci beaucoup pour votre aide.", "شكراً جزيلاً لمساعدتكم.", "تحيات", masteryLevel = 3),
        VocabEntity("v_fr_3", "fr_a1_2", "fr", "A1", "Étudiant", "/e.ty.djɑ̃/", "طالب", "Je suis étudiant en médecine.", "أنا طالب طب.", "تعليم"),
        VocabEntity("v_fr_4", "fr_a1_3", "fr", "A1", "L'addition", "/la.di.sjɔ̃/", "الحساب", "L'addition, s'il vous plaît.", "الحساب من فضلك.", "مقهى", wrongCount = 1),
        VocabEntity("v_fr_5", "fr_a1_3", "fr", "A1", "Boulangerie", "/bu.lɑ̃ʒ.ʁi/", "مخبز", "La boulangerie est ouverte.", "المخبز مفتوح.", "أماكن"),
        VocabEntity("v_fr_6", "fr_a2_1", "fr", "A2", "Voyage", "/vwa.jaʒ/", "سفر / رحلة", "Bon voyage et à bientôt !", "رحلة سعيدة وإلى اللقاء قريباً!", "سفر"),
        VocabEntity("v_fr_7", "fr_b1_1", "fr", "B1", "Opportunité", "/ɔ.pɔʁ.ty.ni.te/", "فرصة", "C'est une belle opportunité.", "إنها فرصة رائعة.", "عمل"),
        VocabEntity("v_fr_8", "fr_b2_1", "fr", "B2", "Cependant", "/sə.pɑ̃.dɑ̃/", "غير أن / مع ذلك", "Il pleut ; cependant, je sors.", "إنها تمطر، ومع ذلك سأخرج.", "أكاديمي"),
        VocabEntity("v_fr_9", "fr_c1_1", "fr", "C1", "Néanmoins", "/ne.ɑ̃.mwɛ̃/", "رغم ذلك", "Néanmoins, l'objectif reste atteint.", "رغم ذلك، تم تحقيق الهدف.", "أكاديمي"),
        VocabEntity("v_fr_10", "fr_c2_1", "fr", "C2", "Inébranlable", "/i.ne.bʁɑ̃.labl/", "راسخ لا يتزعزع", "Une confiance inébranlable.", "ثقة راسخة لا تتزعزع.", "بلاغة")
    )

    val questions: List<QuizQuestionEntity> = listOf(
        // All 7 Question Types showcased in English A1 & shared quizzes
        QuizQuestionEntity(
            id = "q_en_1", lessonId = "en_a1_1", languageCode = "en", levelCode = "A1",
            type = "mcq",
            promptAr = "ما هي التحية الأنسب عند لقاء شخص لأول مرة؟",
            targetText = "First meeting greeting",
            optionsSerialized = "Nice to meet you!||See you yesterday||Keep the change||Turn left",
            correctAnswer = "Nice to meet you!",
            explanationAr = "نستخدم Nice to meet you! للتعبير عن السعادة بلقاء شخص جديد."
        ),
        QuizQuestionEntity(
            id = "q_en_2", lessonId = "en_a1_1", languageCode = "en", levelCode = "A1",
            type = "word_order",
            promptAr = "رتّب الكلمات لتكوين جملة صحيحة:",
            targetText = "مرحباً، اسمي عمر",
            optionsSerialized = "name||Hello,||Omar.||is||my",
            correctAnswer = "Hello, my name is Omar.",
            explanationAr = "الترتيب الصحيح في الإنجليزية: التحية + الضمير my + الاسم name + الفعل is + الاسم."
        ),
        QuizQuestionEntity(
            id = "q_en_3", lessonId = "en_a1_2", languageCode = "en", levelCode = "A1",
            type = "fill_blank",
            promptAr = "أكمل الفراغ بالفعل الصحيح (to be):",
            targetText = "She ___ very kind.",
            optionsSerialized = "am||is||are||be",
            correctAnswer = "is",
            explanationAr = "مع الضمائر المفردة الغائبة (he / she / it) نستخدم الفعل is دائماً."
        ),
        QuizQuestionEntity(
            id = "q_en_4", lessonId = "en_a1_3", languageCode = "en", levelCode = "A1",
            type = "listening",
            promptAr = "استمع للجملة ثم اختر معناها الصحيح:",
            targetText = "Can I have a coffee, please?",
            optionsSerialized = "هل يمكنني الحصول على قهوة من فضلك؟||أين محطة القطار؟||كم الساعة الآن؟||أراك غداً في المكتب",
            correctAnswer = "هل يمكنني الحصول على قهوة من فضلك؟",
            explanationAr = "تُستخدم عبارة Can I have... للطلب بأسلوب مهذب في المقاهي والمطاعم."
        ),
        QuizQuestionEntity(
            id = "q_en_5", lessonId = "en_a1_1", languageCode = "en", levelCode = "A1",
            type = "translation",
            promptAr = "اختر الترجمة الإنجليزية الدقيقة لجملة: (أنا طالب مجتهد)",
            targetText = "أنا طالب مجتهد",
            optionsSerialized = "I am a hardworking student.||I are a student.||He am a good teacher.||We is happy today.",
            correctAnswer = "I am a hardworking student.",
            explanationAr = "مع الضمير I نستخدم am، والصفة hardworking تأتي قبل الاسم student."
        ),
        QuizQuestionEntity(
            id = "q_en_6", lessonId = "en_a1_1", languageCode = "en", levelCode = "A1",
            type = "matching",
            promptAr = "طابق الكلمات الإنجليزية مع معانيها الصحيحة:",
            targetText = "المطابقة التفاعلية",
            optionsSerialized = "Welcome=أهلاً وسهلاً||Morning=الصباح||Coffee=قهوة||Journey=رحلة",
            correctAnswer = "Welcome=أهلاً وسهلاً||Morning=الصباح||Coffee=قهوة||Journey=رحلة",
            explanationAr = "مطابقة ممتازة! حفظ الكلمات ضمن سياق يثبّت معناها في الذاكرة طويلة المدى."
        ),
        QuizQuestionEntity(
            id = "q_en_7", lessonId = "en_a1_2", languageCode = "en", levelCode = "A1",
            type = "grammar",
            promptAr = "أي الجمل التالية صحيحة نحوياً في السؤال؟",
            targetText = "تشكيل السؤال بفعل to be",
            optionsSerialized = "Are they ready?||They are ready?||Is they ready?||Am they ready?",
            correctAnswer = "Are they ready?",
            explanationAr = "عند السؤال نضع الفعل المساعد Are قبل الفاعل الجمع they."
        ),
        QuizQuestionEntity(
            id = "q_en_8", lessonId = "en_a2_1", languageCode = "en", levelCode = "A2",
            type = "grammar",
            promptAr = "اختر صيغة الماضي الصحيح للفعل go:",
            targetText = "Yesterday I ___ to the library.",
            optionsSerialized = "went||goed||going||gone",
            correctAnswer = "went",
            explanationAr = "الفعل go فعل شاذ، ماضيه البسيط هو went."
        ),
        QuizQuestionEntity(
            id = "q_en_9", lessonId = "en_b1_1", languageCode = "en", levelCode = "B1",
            type = "fill_blank",
            promptAr = "أكمل الجملة بالمضارع التام الصحيح:",
            targetText = "She ___ worked here since 2022.",
            optionsSerialized = "has||have||did||was",
            correctAnswer = "has",
            explanationAr = "نستخدم has مع الضمير she في زمن المضارع التام متبوعاً بالتصريف الثالث."
        ),

        // French Questions
        QuizQuestionEntity(
            id = "q_fr_1", lessonId = "fr_a1_1", languageCode = "fr", levelCode = "A1",
            type = "mcq",
            promptAr = "كيف تقول «مرحباً، اسمي سارة» بالفرنسية؟",
            targetText = "التعريف بالنفس",
            optionsSerialized = "Bonjour, je m'appelle Sara.||Merci, au revoir Sara.||Je voudrais un café.||Il est midi.",
            correctAnswer = "Bonjour, je m'appelle Sara.",
            explanationAr = "عبارة Je m'appelle تعني حرفياً «أنا أُسمّى» وتُستخدم لتقديم الاسم."
        ),
        QuizQuestionEntity(
            id = "q_fr_2", lessonId = "fr_a1_2", languageCode = "fr", levelCode = "A1",
            type = "fill_blank",
            promptAr = "أكمل بتصريف فعل être مع الضمير Nous:",
            targetText = "Nous ___ prêts.",
            optionsSerialized = "sommes||suis||êtes||sont",
            correctAnswer = "sommes",
            explanationAr = "تصريف فعل être مع Nous (نحن) هو sommes."
        ),
        QuizQuestionEntity(
            id = "q_fr_3", lessonId = "fr_a1_3", languageCode = "fr", levelCode = "A1",
            type = "listening",
            promptAr = "استمع للطلب ثم اختر معناه:",
            targetText = "L'addition, s'il vous plaît.",
            optionsSerialized = "الحساب من فضلك||أين المخرج؟||أريد غرفة لشخصين||شكراً على الدعوة",
            correctAnswer = "الحساب من فضلك",
            explanationAr = "L'addition تعني الفاتورة أو الحساب في المطاعم والمقاهي الفرنسية."
        ),
        QuizQuestionEntity(
            id = "q_fr_4", lessonId = "fr_a1_1", languageCode = "fr", levelCode = "A1",
            type = "word_order",
            promptAr = "رتّب الكلمات لتكوين تحية فرنسية صحيحة:",
            targetText = "شكراً جزيلاً لمساعدتك",
            optionsSerialized = "aide.||beaucoup||pour||Merci||votre",
            correctAnswer = "Merci beaucoup pour votre aide.",
            explanationAr = "Merci beaucoup (شكراً جزيلاً) يتبعها pour (لـ/من أجل) ثم votre aide."
        ),
        QuizQuestionEntity(
            id = "q_fr_5", lessonId = "fr_a1_1", languageCode = "fr", levelCode = "A1",
            type = "matching",
            promptAr = "طابق الكلمات الفرنسية مع معناها بالعربية:",
            targetText = "المطابقة الفرنسية",
            optionsSerialized = "Bonjour=مرحباً||Merci=شكراً||Voyage=رحلة||Boulangerie=مخبز",
            correctAnswer = "Bonjour=مرحباً||Merci=شكراً||Voyage=رحلة||Boulangerie=مخبز",
            explanationAr = "ممتاز! هذه من أكثر الكلمات استخداماً في التواصل اليومي بالفرنسية."
        ),
        QuizQuestionEntity(
            id = "q_fr_6", lessonId = "fr_a2_1", languageCode = "fr", levelCode = "A2",
            type = "grammar",
            promptAr = "اختر الصيغة الصحيحة في الماضي المركب (Passé composé):",
            targetText = "Hier, j'___ visité Paris.",
            optionsSerialized = "ai||suis||as||avons",
            correctAnswer = "ai",
            explanationAr = "الفعل visiter يأخذ الفعل المساعد avoir، وتصريفه مع je هو ai."
        )
    )

    val challenges: List<DailyChallengeEntity> = listOf(
        DailyChallengeEntity("ch_d1", "أكمل درساً واحداً اليوم", "تعلّم مهارة جديدة وحافظ على سلسلتك", 1, 1, 50, isWeekly = false, isClaimed = false, type = "lessons"),
        DailyChallengeEntity("ch_d2", "راجع 5 كلمات في الدفتر", "ثبّت المفردات بنظام التكرار المتباعد", 5, 2, 40, isWeekly = false, isClaimed = false, type = "vocab"),
        DailyChallengeEntity("ch_d3", "اجتز اختباراً تفاعلياً", "اختبر نفسك واكسب نقاطاً إضافية", 1, 0, 60, isWeekly = false, isClaimed = false, type = "quiz"),
        DailyChallengeEntity("ch_w1", "تحدي الأسبوع: 5 دروس", "أنجز 5 دروس خلال هذا الأسبوع لشارة التميز", 5, 1, 200, isWeekly = true, isClaimed = false, type = "lessons"),
        DailyChallengeEntity("ch_w2", "بطل النطق: 3 تدريبات صوتية", "تدرّب على النطق الإنجليزي والفرنسي بالميكروفون", 3, 1, 150, isWeekly = true, isClaimed = false, type = "listening")
    )

    val announcements: List<AnnouncementEntity> = listOf(
        AnnouncementEntity(
            id = "ann_1",
            titleAr = "مرحباً بك في لِسَان!",
            bodyAr = "ابدأ باختبار تحديد المستوى لتخصيص دروسك في الإنجليزية والفرنسية من A1 إلى C2.",
            languageFilter = "all",
            isActive = true
        ),
        AnnouncementEntity(
            id = "ann_2",
            titleAr = "أضيف قسم الاستماع بالمقهى",
            bodyAr = "جرّب تدريبات النطق التفاعلية بالسرعة البطيئة والطبيعية لرفع ثقتك في المحادثة.",
            languageFilter = "en",
            isActive = true
        )
    )

    val defaultAiConfig = AiConfigEntity(
        id = 1,
        systemPersonaAr = "أستاذ لِسَان الذكي: صبور، مشجع، يصحح الأخطاء بلطف ويشرح القواعد بالعربية الواضحة.",
        defaultSpeechSpeed = 1.0f,
        freeDailyMessagesLimit = 10,
        autoExplainArabic = true,
        tutorEnabled = true
    )

    val leaderboard: List<LeaderboardEntryEntity> = listOf(
        LeaderboardEntryEntity("lb_1", "سارة العتيبي", "B2", "الإنجليزية", 1840, 21),
        LeaderboardEntryEntity("lb_2", "يوسف بنعلي", "B1", "الفرنسية", 1520, 14),
        LeaderboardEntryEntity("lb_3", "نور الهدى", "A2", "الإنجليزية", 1290, 11),
        LeaderboardEntryEntity("lb_4", "كريم حداد", "B1", "الفرنسية", 980, 9),
        LeaderboardEntryEntity("lb_5", "ليلى الشامسي", "A2", "الإنجليزية", 760, 7)
    )
}
