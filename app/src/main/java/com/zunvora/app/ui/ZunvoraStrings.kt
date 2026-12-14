package com.zunvora.app.ui

import com.zunvora.app.data.catalog.GameCategory

data class AppCopy(
    val isArabic: Boolean,
    val appTitle: String,
    val subtitle: String,
    val tabGames: String,
    val tabSettings: String,
    val offlineBadge: String,
    val searchPlaceholder: String,
    val searchToggle: String,
    val noResults: String,
    val playNow: String,
    val gameInfoLabel: String,
    val sizeLabel: String,
    val modeLabel: String,
    val licenseLabel: String,
    val offlineReady: String,
    val bestScoreLabel: String,
    val playsCountLabel: String,
    val appearanceTitle: String,
    val darkThemeLabel: String,
    val soundTitle: String,
    val soundDesc: String,
    val vibrationTitle: String,
    val vibrationDesc: String,
    val languageSectionTitle: String,
    val languageSubtitle: String,
    val arabicOption: String,
    val englishOption: String,
    val notificationsTitle: String,
    val notificationsDesc: String,
    val licensesTitle: String,
    val licensesDesc: String,
    val licensesDialogTitle: String,
    val closeLabel: String,
    val exitTitle: String,
    val exitMessage: String,
    val exitConfirm: String,
    val exitCancel: String,
    val resumeLabel: String,
    val savedProgressTitle: String
) {
    fun categoryLabel(category: GameCategory): String = when (category) {
        GameCategory.ALL -> if (isArabic) "الكل" else "All"
        GameCategory.PUZZLE_BRAIN -> if (isArabic) "ألغاز وذكاء" else "Puzzle & Brain"
        GameCategory.RACING -> if (isArabic) "سباقات" else "Racing"
        GameCategory.CARS -> if (isArabic) "سيارات" else "Cars"
        GameCategory.PLATFORMER -> if (isArabic) "منصات وقفز" else "Platformer"
        GameCategory.ARCADE -> if (isArabic) "أركيد" else "Arcade"
        GameCategory.ADVENTURE -> if (isArabic) "مغامرات" else "Adventure"
        GameCategory.SPORTS -> if (isArabic) "رياضة" else "Sports"
        GameCategory.BALL -> if (isArabic) "ألعاب الكرة" else "Ball Games"
        GameCategory.MATCHING -> if (isArabic) "مطابقة" else "Matching"
        GameCategory.MEMORY -> if (isArabic) "ذاكرة" else "Memory"
        GameCategory.BOARD -> if (isArabic) "طاولة" else "Board"
        GameCategory.SKILL -> if (isArabic) "مهارة وسرعة" else "Skill & Speed"
        GameCategory.CLASSIC -> if (isArabic) "كلاسيكية" else "Classic"
        GameCategory.STRATEGY -> if (isArabic) "استراتيجية" else "Strategy"
    }
}

fun appCopy(isArabic: Boolean): AppCopy = if (isArabic) {
    AppCopy(
        isArabic = true,
        appTitle = "ZUNVORA",
        subtitle = "57 لعبة حقيقية بدون نت",
        tabGames = "الألعاب",
        tabSettings = "الإعدادات",
        offlineBadge = "بدون نت",
        searchPlaceholder = "ابحث عن لعبة أو تصنيف...",
        searchToggle = "بحث",
        noResults = "لا توجد ألعاب مطابقة لبحثك.",
        playNow = "العب الآن",
        gameInfoLabel = "تفاصيل اللعبة",
        sizeLabel = "الحجم",
        modeLabel = "التشغيل",
        licenseLabel = "الترخيص",
        offlineReady = "مدمجة • بدون إنترنت 100%",
        bestScoreLabel = "أعلى نتيجة",
        playsCountLabel = "مرات اللعب",
        appearanceTitle = "المظهر",
        darkThemeLabel = "الوضع الداكن",
        soundTitle = "الصوت والمؤثرات",
        soundDesc = "تفعيل المؤثرات الصوتية داخل الألعاب",
        vibrationTitle = "الاهتزاز اللمسي",
        vibrationDesc = "تفعيل الاهتزاز عند التفاعل والفوز",
        languageSectionTitle = "لغة التطبيق",
        languageSubtitle = "اختر لغة الواجهة واتجاه العرض",
        arabicOption = "العربية",
        englishOption = "English",
        notificationsTitle = "الإشعارات",
        notificationsDesc = "تنبيهات التحديثات عند توفر الإنترنت",
        licensesTitle = "إشعارات التراخيص والمطورين",
        licensesDesc = "عرض تراخيص المصادر المفتوحة المدمجة (MIT / Apache-2.0)",
        licensesDialogTitle = "التراخيص مفتوحة المصدر",
        closeLabel = "إغلاق",
        exitTitle = "إغلاق ZUNVORA",
        exitMessage = "هل تريد الخروج من التطبيق؟",
        exitConfirm = "خروج",
        exitCancel = "إلغاء",
        resumeLabel = "استئناف",
        savedProgressTitle = "تقدم محفوظ"
    )
} else {
    AppCopy(
        isArabic = false,
        appTitle = "ZUNVORA",
        subtitle = "57 OFFLINE NATIVE GAMES",
        tabGames = "Games",
        tabSettings = "Settings",
        offlineBadge = "Offline",
        searchPlaceholder = "Search games or genres...",
        searchToggle = "Search",
        noResults = "No games match your search.",
        playNow = "Play Now",
        gameInfoLabel = "Game Details",
        sizeLabel = "Size",
        modeLabel = "Mode",
        licenseLabel = "License",
        offlineReady = "Built-in • 100% Offline",
        bestScoreLabel = "Best Score",
        playsCountLabel = "Plays",
        appearanceTitle = "Appearance",
        darkThemeLabel = "Dark Theme",
        soundTitle = "Sound Effects",
        soundDesc = "Enable audio cues during gameplay",
        vibrationTitle = "Haptic Vibration",
        vibrationDesc = "Enable tactile vibration feedback",
        languageSectionTitle = "App Language",
        languageSubtitle = "Choose interface language and layout direction",
        arabicOption = "العربية",
        englishOption = "English",
        notificationsTitle = "Notifications",
        notificationsDesc = "App update alerts when connected",
        licensesTitle = "Open-Source Licenses & Credits",
        licensesDesc = "View MIT and Apache-2.0 attributions for bundled engines",
        licensesDialogTitle = "Open-Source Notices",
        closeLabel = "Close",
        exitTitle = "Exit ZUNVORA",
        exitMessage = "Do you want to exit the app?",
        exitConfirm = "Exit",
        exitCancel = "Cancel",
        resumeLabel = "Resume",
        savedProgressTitle = "Saved Progress"
    )
}
