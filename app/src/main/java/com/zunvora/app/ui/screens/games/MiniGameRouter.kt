package com.zunvora.app.ui.screens.games

import androidx.compose.runtime.Composable

@Composable
fun MiniGameRouter(
    gameId: String,
    isArabic: Boolean,
    bestScore: Int,
    savedStateJson: String?,
    onSaveState: (String, String) -> Unit,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    when (gameId) {
        // Board & Strategy Pack A
        "tic_tac_toe" -> TicTacToeGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "connect_four" -> ConnectFourGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "reversi_othello" -> ReversiOthelloGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "peg_solitaire" -> PegSolitaireGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "battleship_fleet" -> BattleshipFleetGameScreen(isArabic, bestScore, onScoreUpdate, onBack)

        // Board & Strategy Pack B
        "checkers_classic" -> CheckersGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "chess_arena" -> ChessArenaGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "backgammon_pro" -> BackgammonGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "dominoes_classic" -> DominoesGameScreen(isArabic, bestScore, onScoreUpdate, onBack)

        // Matching & Merge Pack
        "block_blast" -> BlockBlastGameScreen(isArabic, bestScore, savedStateJson, onSaveState, onScoreUpdate, onBack)
        "fruit_merge" -> FruitMergeGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "same_game" -> SameGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "gem_match3" -> GemMatch3GameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "bubble_shooter" -> BubbleShooterGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "color_flood" -> ColorFloodGameScreen(isArabic, bestScore, onScoreUpdate, onBack)

        // Logic Puzzles Pack A
        "fifteen_puzzle" -> FifteenPuzzleGameScreen(isArabic, bestScore, savedStateJson, onSaveState, onScoreUpdate, onBack)
        "lights_out" -> LightsOutGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "tower_of_hanoi" -> TowerOfHanoiGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "mastermind_guess" -> MastermindGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "verbus_words" -> VerbusWordGameScreen(isArabic, bestScore, onScoreUpdate, onBack)

        // Logic Puzzles Pack B
        "untangle_web" -> UntangleWebGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "net_pipes" -> NetPipesGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "bridges_hashi" -> BridgesHashiGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "unruly_binary" -> UnrulyBinaryGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "nonogram_picross" -> NonogramPicrossGameScreen(isArabic, bestScore, onScoreUpdate, onBack)

        // Memory, Skill & Card Pack
        "memory_match" -> MemoryMatchGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "simon_echo" -> SimonEchoGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "video_poker" -> VideoPokerGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "whack_critters" -> WhackCrittersGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "reaction_dash" -> ReactionDashGameScreen(isArabic, bestScore, onScoreUpdate, onBack)

        // Action, Cars & Racing Pack
        "turbo_drift_cars" -> TurboDriftCarsGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "neon_gp_racing" -> NeonGpRacingGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "hill_climb_buggy" -> HillClimbBuggyGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "sky_flap_dash" -> SkyFlapDashGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "dungeon_quest" -> DungeonQuestGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "temple_relic_run" -> TempleRelicRunGameScreen(isArabic, bestScore, onScoreUpdate, onBack)

        // Ball, Sports & Arcade Pack
        "brick_blast" -> BrickBlastGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "penalty_striker" -> PenaltyStrikerGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "hoop_swish" -> HoopSwishGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "strike_bowling" -> StrikeBowlingGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "mini_golf_putt" -> MiniGolfPuttGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "neon_pinball" -> NeonPinballGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "cyber_pong" -> CyberPongGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
        "asteroid_blaster" -> AsteroidBlasterGameScreen(isArabic, bestScore, onScoreUpdate, onBack)

        else -> TicTacToeGameScreen(isArabic, bestScore, onScoreUpdate, onBack)
    }
}
