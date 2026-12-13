package com.zunvora.app.ui

import com.zunvora.app.data.catalog.GameCategory

data class AppCopy(
    val isArabic: Boolean,
    val appTitle: String,
    val subtitle: String,
    val tabGames: String,
    val tabFavorites: String,
    val tabSettings: String,
    val offlineBadge: String,
    val searchPlaceholder: String,
    val searchToggle: String,
    val noResults: String,
    val favoritesEmptyTitle: String,
    val favoritesEmptySubtitle: String,
    val browseGames: String,
    val recentTitle: String,
    val playNow: String,
    val favoriteAdd: String,
    val favoriteAdded: String,
    val gameInfoLabel: String,
    val sizeLabel: String,
    val modeLabel: String,
    val offlineReady: String,
    val bestScoreLabel: String,
    val playsCountLabel: String,
    val appearanceTitle: String,
    val darkThemeLabel: String,
    val languageSectionTitle: String,
    val languageSubtitle: String,
    val arabicOption: String,
    val englishOption: String,
    val notificationsTitle: String,
    val notificationsDesc: String,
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
        GameCategory.ADVENTURE -> if (isArabic) "مغامرات" else "Adventure"
        GameCategory.RACING -> if (isArabic) "سباقات" else "Racing"
        GameCategory.PLATFORMER -> if (isArabic) "منصات" else "Platformer"
        GameCategory.ARCADE -> if (isArabic) "أركيد" else "Arcade"
        GameCategory.SPORTS -> if (isArabic) "رياضة" else "Sports"
        GameCategory.PUZZLE -> if (isArabic) "ألغاز" else "Puzzle"
    }
}

fun appCopy(isArabic: Boolean): AppCopy = if (isArabic) {
    AppCopy(
        isArabic = true,
        appTitle = "ZUNVORA",
        subtitle = "ألعاب بدون إنترنت",
        tabGames = "الألعاب",
        tabFavorites = "المفضلة",
        tabSettings = "الإعدادات",
        offlineBadge = "بدون نت",
        searchPlaceholder = "ابحث عن لعبة...",
        searchToggle = "بحث",
        noResults = "لا توجد ألعاب مطابقة لبحثك.",
        favoritesEmptyTitle = "المفضلة فارغة حاليًا",
        favoritesEmptySubtitle = "اضغط على أيقونة القلب فوق أي لعبة لإضافتها هنا.",
        browseGames = "تصفح الألعاب",
        recentTitle = "سجل اللعب وأعلى النتائج",
        playNow = "العب الآن",
        favoriteAdd = "أضف للمفضلة",
        favoriteAdded = "في المفضلة",
        gameInfoLabel = "تفاصيل اللعبة",
        sizeLabel = "الحجم",
        modeLabel = "التشغيل",
        offlineReady = "فردي • بدون إنترنت 100%",
        bestScoreLabel = "أعلى نتيجة",
        playsCountLabel = "مرات اللعب",
        appearanceTitle = "المظهر",
        darkThemeLabel = "الوضع الداكن",
        languageSectionTitle = "لغة التطبيق",
        languageSubtitle = "اختر لغة الواجهة واتجاه العرض",
        arabicOption = "العربية",
        englishOption = "English",
        notificationsTitle = "الإشعارات",
        notificationsDesc = "تنبيهات الألعاب والتحديثات عند توفر الإنترنت",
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
        subtitle = "OFFLINE ARCADE",
        tabGames = "Games",
        tabFavorites = "Favorites",
        tabSettings = "Settings",
        offlineBadge = "Offline",
        searchPlaceholder = "Search games...",
        searchToggle = "Search",
        noResults = "No games match your search.",
        favoritesEmptyTitle = "No favorite games yet",
        favoritesEmptySubtitle = "Tap the heart icon on any game square to save it here.",
        browseGames = "Browse Games",
        recentTitle = "Recent Activity & High Scores",
        playNow = "Play Now",
        favoriteAdd = "Add to Favorites",
        favoriteAdded = "Favorited",
        gameInfoLabel = "Game Details",
        sizeLabel = "Size",
        modeLabel = "Mode",
        offlineReady = "Solo • 100% Offline",
        bestScoreLabel = "Best Score",
        playsCountLabel = "Plays",
        appearanceTitle = "Appearance",
        darkThemeLabel = "Dark Theme",
        languageSectionTitle = "App Language",
        languageSubtitle = "Choose interface language and layout direction",
        arabicOption = "العربية",
        englishOption = "English",
        notificationsTitle = "Notifications",
        notificationsDesc = "Game alerts and updates when online",
        closeLabel = "Close",
        exitTitle = "Exit ZUNVORA",
        exitMessage = "Do you want to exit the app?",
        exitConfirm = "Exit",
        exitCancel = "Cancel",
        resumeLabel = "Resume",
        savedProgressTitle = "Saved Progress"
    )
}
