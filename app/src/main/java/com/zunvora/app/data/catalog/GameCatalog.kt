package com.zunvora.app.data.catalog

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.zunvora.app.R

enum class GameCategory {
    ALL,
    ADVENTURE,
    ARCADE,
    PLATFORMER,
    RACING,
    SPORTS,
    PUZZLE_BRAIN,
    BOARD,
    CLASSIC
}

enum class GameLaunchTarget {
    QUILLY,
    UNLUCKY,
    DARK_MATTER,
    GIGAGAL,
    ASTEROIDS_RETRO,
    CUBOC,
    PAX_BRITANNICA,
    OMO_NEON,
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

@Immutable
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
    val launchTarget: GameLaunchTarget,
    val licenseNotice: String
) {
    val searchText: String = "$titleEn $titleAr $subtitleEn $subtitleAr".lowercase()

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
            subtitleAr = "مغامرات أكشن RPG",
            descriptionEn = "Explore hand-crafted Tiled maps, battle goblins and minotaurs, level up abilities, and collect mana orbs offline.",
            descriptionAr = "استكشف خرائط متكاملة، واجه الوحوش والزعماء، وطوّر مهارات القتال والسحر بالكامل دون إنترنت.",
            sizeLabel = "15 MB",
            category = GameCategory.ADVENTURE,
            coverResId = R.drawable.img_cover_quilly,
            launchTarget = GameLaunchTarget.QUILLY,
            licenseNotice = "Simon Klausner (Quillraven) • MIT"
        ),
        GameItem(
            id = "unlucky_rpg",
            titleEn = "Unlucky RPG",
            titleAr = "زنزانة أنلاكي RPG",
            subtitleEn = "Dungeon Crawler & Loot",
            subtitleAr = "آر بي جي وقتال زعماء",
            descriptionEn = "Venture across Slime Forest, Spooky Graveyard, and Frosty Cave in a full turn-based dungeon RPG with shops, gear, weather, and boss fights.",
            descriptionAr = "خض مغامرة RPG كاملة عبر عوالم متعددة مع متاجر معدات وترقيات قتالية وقتال زعماء وحفظ تقدم متكامل دون نت.",
            sizeLabel = "2.2 MB",
            category = GameCategory.ADVENTURE,
            coverResId = R.drawable.img_cover_unlucky,
            launchTarget = GameLaunchTarget.UNLUCKY,
            licenseNotice = "Ming Li (mingli1/Unlucky) • MIT"
        ),
        GameItem(
            id = "dark_matter",
            titleEn = "Dark Matter",
            titleAr = "المادة المظلمة",
            subtitleEn = "Sci-Fi Space Autoscroller",
            subtitleAr = "مناورة فضائية سريعة",
            descriptionEn = "Steer through relentless asteroid and alien waves with dynamic shaders, speed boosts, shields, and progressive boss threats.",
            descriptionAr = "ناور بمركبتك وسط موجات النيازك والأعداء مع الدروع ومعززات السرعة ومؤثرات الشيدر والصوت دون إنترنت.",
            sizeLabel = "1.8 MB",
            category = GameCategory.ARCADE,
            coverResId = R.drawable.img_cover_darkmatter,
            launchTarget = GameLaunchTarget.DARK_MATTER,
            licenseNotice = "Simon Klausner (Quillraven/Dark-Matter) • MIT"
        ),
        GameItem(
            id = "gigagal",
            titleEn = "GigaGal",
            titleAr = "جيجا جال",
            subtitleEn = "Action Blaster Platformer",
            subtitleAr = "منصات وإطلاق نار",
            descriptionEn = "Run, jump, blast patrolling robot drones, grab cannon ammo pickups, and reach exit portals across sci-fi stages using responsive touch controls.",
            descriptionAr = "اركض واقفز وأطلق الليزر على الروبوتات عبر مراحل منصات متكاملة مع أزرار تحكم على الشاشة دون إنترنت.",
            sizeLabel = "0.5 MB",
            category = GameCategory.PLATFORMER,
            coverResId = R.drawable.img_cover_gigagal,
            launchTarget = GameLaunchTarget.GIGAGAL,
            licenseNotice = "Udacity ud406 (GigaGal) • MIT"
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
            launchTarget = GameLaunchTarget.MARTIAN_RUN,
            licenseNotice = "William Mora • Apache-2.0"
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
            launchTarget = GameLaunchTarget.CAR_GAME,
            licenseNotice = "Isaías Santana • MIT"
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
            launchTarget = GameLaunchTarget.SUPER_JUMPER,
            licenseNotice = "Mario Zechner & David Saltares • Apache-2.0"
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
            launchTarget = GameLaunchTarget.INVADERS,
            licenseNotice = "libGDX Contributors • Apache-2.0"
        ),
        GameItem(
            id = "asteroids_retro",
            titleEn = "Asteroids Retro",
            titleAr = "أستيرويدز الكلاسيكية",
            subtitleEn = "Vector Space Shooter",
            subtitleAr = "تصويب فضائي كلاسيكي",
            descriptionEn = "Pilot your thruster starfighter with an on-screen TouchPad, shatter drifting asteroids, evade flying saucers, and chase arcade high scores.",
            descriptionAr = "قُد سفينتك الفضائية بالتحكم اللمسي وحطم الكويكبات والأطباق الطائرة بمؤثرات صوتية كلاسيكية.",
            sizeLabel = "0.9 MB",
            category = GameCategory.ARCADE,
            coverResId = R.drawable.img_cover_asteroids,
            launchTarget = GameLaunchTarget.ASTEROIDS_RETRO,
            licenseNotice = "Wasin Thonkaew (haxpor/asteroids) • MIT"
        ),
        GameItem(
            id = "cuboc_platformer",
            titleEn = "Cuboc",
            titleAr = "روبوت كيوبوك",
            subtitleEn = "Laser Puzzle Platformer",
            subtitleAr = "منصات وألغاز ليزر",
            descriptionEn = "Guide Bob and his companion Cube across obstacle stages with moving spikes, lasers, rockets, and on-screen touch controls offline.",
            descriptionAr = "اقفز وحرّك المكعب لتفادي الليزر والصواريخ والأشواك المتحركة عبر مراحل منصات ممتعة بالكامل دون إنترنت.",
            sizeLabel = "0.3 MB",
            category = GameCategory.PLATFORMER,
            coverResId = R.drawable.img_cover_cuboc,
            launchTarget = GameLaunchTarget.CUBOC,
            licenseNotice = "Mario Zechner / libGDX • Apache-2.0"
        ),
        GameItem(
            id = "pax_britannica",
            titleEn = "Pax Britannica",
            titleAr = "معركة الأعماق RTS",
            subtitleEn = "Underwater One-Touch RTS",
            subtitleAr = "استراتيجية وقتال بحري",
            descriptionEn = "Command an underwater mothership in intense one-touch fleet battles against smart AI opponents—deploy fighters, bombers, and frigates.",
            descriptionAr = "قُد غواصتك الأم في معارك بحرية استراتيجية بلمسة واحدة لإنتاج المقاتلات والقاذفات وهزيمة أسطول الذكاء الاصطناعي دون نت.",
            sizeLabel = "1.6 MB",
            category = GameCategory.ARCADE,
            coverResId = R.drawable.img_cover_pax,
            launchTarget = GameLaunchTarget.PAX_BRITANNICA,
            licenseNotice = "No Fun Games / Stefan Wagner (libGDX) • MIT"
        ),
        GameItem(
            id = "omo_neon",
            titleEn = "OMO Neon",
            titleAr = "تحدي النيون OMO",
            subtitleEn = "Neon Grid Reflex Puzzle",
            subtitleAr = "أركيد وألغاز نيون",
            descriptionEn = "Memorize glowing tile patterns and swipe or tap swiftly before the neon timer expires across escalating difficulty levels.",
            descriptionAr = "تذكّر أنماط المربعات المضيئة وتفاعل بسرعة باللمس والسحب قبل انتهاء الوقت مع مستويات متصاعدة دون إنترنت.",
            sizeLabel = "0.4 MB",
            category = GameCategory.ARCADE,
            coverResId = R.drawable.img_cover_omo,
            launchTarget = GameLaunchTarget.OMO_NEON,
            licenseNotice = "Wasin Thonkaew (haxpor/omo) • MIT"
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
            launchTarget = GameLaunchTarget.AIR_HOCKEY,
            licenseNotice = "David Kaluta • MIT"
        ),
        GameItem(
            id = "tetris_drop",
            titleEn = "Block Drop (Tetris)",
            titleAr = "تتريس الكلاسيكية",
            subtitleEn = "Classic Arcade Blocks",
            subtitleAr = "كلاسيكية وتكديس الكتل",
            descriptionEn = "Stack falling tetrominoes, clear lines to level up, and resume your active board anytime offline.",
            descriptionAr = "رتّب الكتل المتساقطة وامسح الصفوف لرفع مستواك مع حفظ اللوحة والعودة لنفس التقدم دون نت.",
            sizeLabel = "0.3 MB",
            category = GameCategory.CLASSIC,
            coverResId = R.drawable.img_cover_tetris,
            launchTarget = GameLaunchTarget.TETRIS,
            licenseNotice = "vitaviva • MIT"
        ),
        GameItem(
            id = "classic_snake",
            titleEn = "Classic Snake",
            titleAr = "الثعبان الكلاسيكي",
            subtitleEn = "Retro Arcade Reflex",
            subtitleAr = "أركيد كلاسيك",
            descriptionEn = "Steer across the grid, eat fruit to grow longer, and automatically save & resume your run offline.",
            descriptionAr = "وجّه الثعبان لالتقاط الطعام وزيادة طولك، مع حفظ تلقائي لاستئناف جولتك في أي وقت دون نت.",
            sizeLabel = "0.2 MB",
            category = GameCategory.CLASSIC,
            coverResId = R.drawable.img_cover_snake,
            launchTarget = GameLaunchTarget.SNAKE,
            licenseNotice = "Mukesh Solanki • MIT"
        ),
        GameItem(
            id = "klondike_solitaire",
            titleEn = "Klondike Solitaire",
            titleAr = "سوليتير كلوندايك",
            subtitleEn = "Classic Card Patience",
            subtitleAr = "ألعاب الورق والطاولة",
            descriptionEn = "Arrange all 52 cards into ascending suit foundations with auto-save so every hand resumes where you left off.",
            descriptionAr = "رتّب أوراق اللعب في 4 مجموعات متصاعدة مع حفظ تلقائي للجولة لمتابعتها عند العودة دون نت.",
            sizeLabel = "0.3 MB",
            category = GameCategory.BOARD,
            coverResId = R.drawable.img_cover_solitaire,
            launchTarget = GameLaunchTarget.SOLITAIRE,
            licenseNotice = "Anton Arhipov • MIT"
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
            category = GameCategory.PUZZLE_BRAIN,
            coverResId = R.drawable.img_cover_wordle,
            launchTarget = GameLaunchTarget.WORDLE,
            licenseNotice = "Olivier Patry • MIT"
        ),
        GameItem(
            id = "game_2048",
            titleEn = "2048 Classic",
            titleAr = "لغز 2048",
            subtitleEn = "Number Merge Puzzle",
            subtitleAr = "ألغاز الأرقام والذكاء",
            descriptionEn = "Slide numbered tiles across the 4×4 grid to combine matching powers of two and resume anytime offline.",
            descriptionAr = "اسحب المربعات في أربعة اتجاهات لدمج الأرقام المتطابقة مع حفظ كامل للوحة دون نت.",
            sizeLabel = "0.3 MB",
            category = GameCategory.PUZZLE_BRAIN,
            coverResId = R.drawable.img_cover_2048,
            launchTarget = GameLaunchTarget.GAME_2048,
            licenseNotice = "Vladyslav Librovskyi / uberspot • MIT"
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
            category = GameCategory.PUZZLE_BRAIN,
            coverResId = R.drawable.img_cover_minesweeper,
            launchTarget = GameLaunchTarget.MINESWEEPER,
            licenseNotice = "Arkadii Ivanov • Apache-2.0"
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
            category = GameCategory.PUZZLE_BRAIN,
            coverResId = R.drawable.img_cover_sudoku,
            launchTarget = GameLaunchTarget.SUDOKU_NOVA,
            licenseNotice = "Sanskar • MIT"
        )
    )

    fun byId(id: String): GameItem? = allGames.firstOrNull { it.id == id }
}
