package com.zunvora.app.data.catalog

import androidx.annotation.DrawableRes
import com.zunvora.app.R

enum class GameCategory {
    ALL,
    ADVENTURE,
    RACING,
    PLATFORMER,
    ARCADE,
    SPORTS,
    PUZZLE
}

enum class GameLaunchTarget {
    QUILLY,
    CAR_GAME,
    MARTIAN_RUN,
    SUPER_JUMPER,
    INVADERS,
    AIR_HOCKEY,
    GAME_2048,
    MINESWEEPER,
    SUDOKU_NOVA,
    TETRIS,
    SNAKE,
    SOLITAIRE,
    WORDLE
}

data class GameItem(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val sizeLabel: String,
    val category: GameCategory,
    @param:DrawableRes val coverResId: Int,
    val launchTarget: GameLaunchTarget
) {
    fun title(isArabic: Boolean): String = if (isArabic) titleAr else titleEn
    fun subtitle(isArabic: Boolean): String = if (isArabic) subtitleAr else subtitleEn
    fun description(isArabic: Boolean): String = if (isArabic) descriptionAr else descriptionEn
}

object GameCatalog {
    val allGames: List<GameItem> = listOf(
        GameItem(
            id = "quilly_adventure",
            titleEn = "Quilly's Adventure",
            titleAr = "مغامرة كويلي",
            subtitleEn = "2D Action RPG",
            subtitleAr = "مغامرات أكشن 2D",
            descriptionEn = "Explore hand-crafted Tiled maps, battle goblins and minotaurs, level up abilities, and collect mana orbs offline.",
            descriptionAr = "استكشف خرائط متكاملة، واجه الوحوش والزعماء، وطوّر مهارات القتال والسحر بالكامل دون إنترنت.",
            sizeLabel = "15 MB",
            category = GameCategory.ADVENTURE,
            coverResId = R.drawable.img_cover_quilly,
            launchTarget = GameLaunchTarget.QUILLY
        ),
        GameItem(
            id = "car_game",
            titleEn = "Highway Racer",
            titleAr = "سباق الطريق السريع",
            subtitleEn = "High-Speed Lane Dodger",
            subtitleAr = "سباق سيارات سريع",
            descriptionEn = "Weave through highway traffic at increasing speeds, dodge rival cars, and beat your personal high score offline.",
            descriptionAr = "تجاوز السيارات المسرعة على الطريق السريع وتفادَ التصادمات وحقق رقمًا قياسيًا جديدًا دون إنترنت.",
            sizeLabel = "3.1 MB",
            category = GameCategory.RACING,
            coverResId = R.drawable.img_cover_cargame,
            launchTarget = GameLaunchTarget.CAR_GAME
        ),
        GameItem(
            id = "martian_run",
            titleEn = "Martian Run!",
            titleAr = "هروب المريخي",
            subtitleEn = "Endless Runner",
            subtitleAr = "جري وتحدي عقبات",
            descriptionEn = "Tap left to slide under flying drones and tap right to leap over alien hazards across an endless Mars horizon.",
            descriptionAr = "اضغط يسار الشاشة للانزلاق أسفل الطائرات أو يمينها للقفز فوق العقبات في لعبة جري حماسية.",
            sizeLabel = "1.0 MB",
            category = GameCategory.PLATFORMER,
            coverResId = R.drawable.img_cover_martianrun,
            launchTarget = GameLaunchTarget.MARTIAN_RUN
        ),
        GameItem(
            id = "super_jumper",
            titleEn = "Super Jumper",
            titleAr = "سوبر جمبر",
            subtitleEn = "Vertical Platformer",
            subtitleAr = "منصات وقفز عمودي",
            descriptionEn = "Climb into the sky using springs and moving platforms, grab coins, and dodge hazards offline.",
            descriptionAr = "اقفز نحو القمة مستفيدًا من المنصات المتحركة والنوابض، واجمع العملات وتجنب العقبات.",
            sizeLabel = "1.5 MB",
            category = GameCategory.PLATFORMER,
            coverResId = R.drawable.img_cover_superjumper,
            launchTarget = GameLaunchTarget.SUPER_JUMPER
        ),
        GameItem(
            id = "gdx_invaders",
            titleEn = "3D Space Invaders",
            titleAr = "غزاة الفضاء 3D",
            subtitleEn = "3D Space Shooter",
            subtitleAr = "أكشن فضائي 3D",
            descriptionEn = "Defend planetary shields against waves of 3D alien invaders using touch-drag steering and rapid laser fire.",
            descriptionAr = "دافع عن الدروع الفضائية في مواجهة موجات الغزاة ثلاثيي الأبعاد بالتحكم باللمس وإطلاق الليزر.",
            sizeLabel = "1.8 MB",
            category = GameCategory.ARCADE,
            coverResId = R.drawable.img_cover_invaders,
            launchTarget = GameLaunchTarget.INVADERS
        ),
        GameItem(
            id = "air_hockey",
            titleEn = "Air Hockey",
            titleAr = "الهوكي الهوائي",
            subtitleEn = "Solo vs Smart AI",
            subtitleAr = "تحدي فردي ضد AI",
            descriptionEn = "Fast-paced native air hockey with Easy, Medium, and Hard solo AI challenge modes completely offline.",
            descriptionAr = "مباريات هوكي سريعة وسلسة في التحدي الفردي ضد الذكاء الاصطناعي بثلاثة مستويات صعوبة دون إنترنت.",
            sizeLabel = "0.6 MB",
            category = GameCategory.SPORTS,
            coverResId = R.drawable.img_cover_airhockey,
            launchTarget = GameLaunchTarget.AIR_HOCKEY
        ),
        GameItem(
            id = "tetris_drop",
            titleEn = "Block Drop (Tetris)",
            titleAr = "تتريس الكلاسيكية",
            subtitleEn = "Classic Arcade Blocks",
            subtitleAr = "أركيد وتكديس الكتل",
            descriptionEn = "Stack falling tetrominoes, clear lines to level up, and resume your active board anytime offline.",
            descriptionAr = "رتّب الكتل المتساقطة وامسح الصفوف لرفع مستواك مع حفظ اللوحة والعودة لنفس التقدم دون نت.",
            sizeLabel = "0.3 MB",
            category = GameCategory.ARCADE,
            coverResId = R.drawable.img_cover_tetris,
            launchTarget = GameLaunchTarget.TETRIS
        ),
        GameItem(
            id = "classic_snake",
            titleEn = "Classic Snake",
            titleAr = "الثعبان الكلاسيكي",
            subtitleEn = "Retro Arcade Reflex",
            subtitleAr = "أركيد كلاسيكي",
            descriptionEn = "Steer across the grid, eat fruit to grow longer, and automatically save & resume your run offline.",
            descriptionAr = "وجّه الثعبان لالتقاط الطعام وزيادة طولك، مع حفظ تلقائي لاستئناف جولتك في أي وقت دون نت.",
            sizeLabel = "0.2 MB",
            category = GameCategory.ARCADE,
            coverResId = R.drawable.img_cover_snake,
            launchTarget = GameLaunchTarget.SNAKE
        ),
        GameItem(
            id = "klondike_solitaire",
            titleEn = "Klondike Solitaire",
            titleAr = "سوليتير كلوندايك",
            subtitleEn = "Classic Card Patience",
            subtitleAr = "ألعاب الورق",
            descriptionEn = "Arrange all 52 cards into ascending suit foundations with auto-save so every hand resumes where you left off.",
            descriptionAr = "رتّب أوراق اللعب في 4 مجموعات متصاعدة مع حفظ تلقائي للجولة لمتابعتها عند العودة دون نت.",
            sizeLabel = "0.3 MB",
            category = GameCategory.PUZZLE,
            coverResId = R.drawable.img_cover_solitaire,
            launchTarget = GameLaunchTarget.SOLITAIRE
        ),
        GameItem(
            id = "wordle_classic",
            titleEn = "Wordle Classic",
            titleAr = "ووردل الكلمات",
            subtitleEn = "5-Letter Word Puzzle",
            subtitleAr = "لغز تخمين الكلمات",
            descriptionEn = "Guess the hidden 5-letter word in six tries using an offline English dictionary with persistent board progress.",
            descriptionAr = "خمن الكلمة الإنجليزية المكونة من 5 أحرف خلال 6 محاولات باستخدام قاموس محلي بدون إنترنت.",
            sizeLabel = "0.4 MB",
            category = GameCategory.PUZZLE,
            coverResId = R.drawable.img_cover_wordle,
            launchTarget = GameLaunchTarget.WORDLE
        ),
        GameItem(
            id = "game_2048",
            titleEn = "2048 Classic",
            titleAr = "لغز 2048",
            subtitleEn = "Number Merge Puzzle",
            subtitleAr = "ألغاز الأرقام",
            descriptionEn = "Slide numbered tiles across the 4×4 grid to combine matching powers of two and resume anytime offline.",
            descriptionAr = "اسحب المربعات في أربعة اتجاهات لدمج الأرقام المتطابقة مع حفظ كامل للوحة دون نت.",
            sizeLabel = "0.3 MB",
            category = GameCategory.PUZZLE,
            coverResId = R.drawable.img_cover_2048,
            launchTarget = GameLaunchTarget.GAME_2048
        ),
        GameItem(
            id = "minesweeper",
            titleEn = "Minesweeper",
            titleAr = "كاسحة الألغام",
            subtitleEn = "Tactical Mine Puzzle",
            subtitleAr = "تحدي كشف الألغام",
            descriptionEn = "Uncover safe squares, place flags accurately, and resume active boards across Beginner, Medium, and Hard tiers.",
            descriptionAr = "اكشف المربعات الآمنة وحدد مواقع الألغام بدقة مع حفظ اللوحة والمؤقت عند الخروج والعودة.",
            sizeLabel = "0.2 MB",
            category = GameCategory.PUZZLE,
            coverResId = R.drawable.img_cover_minesweeper,
            launchTarget = GameLaunchTarget.MINESWEEPER
        ),
        GameItem(
            id = "sudoku_nova",
            titleEn = "SudokuNova",
            titleAr = "سودوكو نوفا",
            subtitleEn = "Logic Grid Puzzle",
            subtitleAr = "ألغاز السودوكو",
            descriptionEn = "Solve uniquely generated Sudoku boards offline across 4 calibrated difficulty tiers with smart hints and auto-save.",
            descriptionAr = "حل ألغاز سودوكو قابلة للحل الفريد محليًا مع تلميحات ذكية وحفظ تلقائي لتقدمك دون إنترنت.",
            sizeLabel = "0.3 MB",
            category = GameCategory.PUZZLE,
            coverResId = R.drawable.img_cover_sudoku,
            launchTarget = GameLaunchTarget.SUDOKU_NOVA
        )
    )

    fun byId(id: String): GameItem? = allGames.firstOrNull { it.id == id }
}
