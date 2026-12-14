package com.zunvora.app.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zunvora.app.ui.LocalZunvoraFeedback
import com.zunvora.app.ui.theme.ZunCoral
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunEmerald
import com.zunvora.app.ui.theme.ZunGold
import kotlin.math.abs
import kotlin.random.Random

// 6. Checkers (8x8 vs AI, king promotions + captures)
@Composable
fun CheckersGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    // 0=empty, 1=player, 2=playerKing, -1=cpu, -2=cpuKing
    fun initCheckers(): IntArray = IntArray(64) { i ->
        val r = i / 8; val c = i % 8
        if ((r + c) % 2 == 1) {
            when {
                r < 3 -> -1
                r > 4 -> 1
                else -> 0
            }
        } else 0
    }

    data class Move(val from: Int, val to: Int, val capture: Int? = null)

    fun legalMoves(b: IntArray, playerSign: Int): List<Move> {
        val captures = mutableListOf<Move>()
        val steps = mutableListOf<Move>()
        for (i in 0..63) {
            val p = b[i]
            if (p == 0 || (p > 0) != (playerSign > 0)) continue
            val r = i / 8; val c = i % 8
            val isKing = abs(p) == 2
            val rDirs = if (isKing) listOf(-1, 1) else if (playerSign > 0) listOf(-1) else listOf(1)
            for (dr in rDirs) {
                for (dc in listOf(-1, 1)) {
                    val nr = r + dr; val nc = c + dc
                    if (nr in 0..7 && nc in 0..7) {
                        val nIdx = nr * 8 + nc
                        if (b[nIdx] == 0) {
                            steps.add(Move(i, nIdx))
                        } else if ((b[nIdx] > 0) != (playerSign > 0)) {
                            val jr = r + dr * 2; val jc = c + dc * 2
                            if (jr in 0..7 && jc in 0..7 && b[jr * 8 + jc] == 0) {
                                captures.add(Move(i, jr * 8 + jc, nIdx))
                            }
                        }
                    }
                }
            }
        }
        return captures.ifEmpty { steps }
    }

    fun applyMove(b: IntArray, m: Move): IntArray {
        val next = b.copyOf()
        var piece = next[m.from]
        next[m.from] = 0
        if (m.capture != null) next[m.capture] = 0
        val destRow = m.to / 8
        if (piece == 1 && destRow == 0) piece = 2
        if (piece == -1 && destRow == 7) piece = -2
        next[m.to] = piece
        return next
    }

    var board by remember { mutableStateOf(initCheckers()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var winner by remember { mutableStateOf<Int?>(null) }

    val playerMoves = remember(board) { legalMoves(board, 1) }

    fun reset() {
        board = initCheckers()
        selected = null
        score = 0
        winner = null
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "الداما الكلاسيكية" else "Checkers",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        val pCount = board.count { it > 0 }
        val cCount = board.count { it < 0 }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "قطعك" else "YOU", "$pCount", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الخصم" else "CPU", "$cCount", Modifier.weight(1f))
            HudStatPill(if (isArabic) "النقاط" else "SCORE", "$score", Modifier.weight(1f))
        }

        if (winner != null) {
            GameResultBanner(
                headline = if (winner == 1) (if (isArabic) "فزت في الداما!" else "You Win!") else (if (isArabic) "انتهت المباراة" else "CPU Wins"),
                detail = "${if (isArabic) "النتيجة" else "Score"}: $score",
                buttonLabel = if (isArabic) "إعادة" else "Play Again",
                onAction = ::reset
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF451A03),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                for (r in 0..7) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        for (c in 0..7) {
                            val idx = r * 8 + c
                            val dark = (r + c) % 2 == 1
                            val piece = board[idx]
                            val isSelected = selected == idx
                            val targetMove = selected?.let { s -> playerMoves.firstOrNull { it.from == s && it.to == idx } }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(
                                        when {
                                            isSelected -> ZunGold.copy(alpha = 0.55f)
                                            targetMove != null -> ZunEmerald.copy(alpha = 0.55f)
                                            dark -> Color(0xFF78350F)
                                            else -> Color(0xFFFDE68A)
                                        }
                                    )
                                    .clickable(enabled = winner == null) {
                                        if (piece > 0 && playerMoves.any { it.from == idx }) {
                                            feedback.tap()
                                            selected = idx
                                        } else if (targetMove != null) {
                                            var next = applyMove(board, targetMove)
                                            if (targetMove.capture != null) {
                                                score += 40
                                                feedback.score()
                                            } else {
                                                feedback.tap()
                                            }
                                            selected = null
                                            val cpuMoves = legalMoves(next, -1)
                                            if (cpuMoves.isEmpty() || next.none { it < 0 }) {
                                                score += 200
                                                winner = 1
                                                feedback.win()
                                                onScoreUpdate(score)
                                            } else {
                                                val chosen = cpuMoves.maxByOrNull { if (it.capture != null) 10 else 1 }!!
                                                next = applyMove(next, chosen)
                                                if (legalMoves(next, 1).isEmpty() || next.none { it > 0 }) {
                                                    winner = -1
                                                    feedback.lose()
                                                }
                                                onScoreUpdate(score)
                                            }
                                            board = next
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (piece != 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize(0.76f)
                                            .clip(CircleShape)
                                            .background(if (piece > 0) ZunGold else Color(0xFF1E293B))
                                            .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (abs(piece) == 2) {
                                            Text("★", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 7. Chess Arena (Full Piece Rules + Pawn Promotion + Check + AI)
@Composable
fun ChessArenaGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    // Uppercase = White (player >0), Lowercase = Black (CPU <0)
    // 1=P, 2=N, 3=B, 4=R, 5=Q, 6=K
    fun initChess(): IntArray = intArrayOf(
        -4, -2, -3, -5, -6, -3, -2, -4,
        -1, -1, -1, -1, -1, -1, -1, -1,
        0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0,
        1, 1, 1, 1, 1, 1, 1, 1,
        4, 2, 3, 5, 6, 3, 2, 4
    )

    fun pieceSymbol(p: Int): String = when (p) {
        6 -> "♔"; 5 -> "♕"; 4 -> "♖"; 3 -> "♗"; 2 -> "♘"; 1 -> "♙"
        -6 -> "♚"; -5 -> "♛"; -4 -> "♜"; -3 -> "♝"; -2 -> "♞"; -1 -> "♟"
        else -> ""
    }

    fun pieceValue(p: Int): Int = when (abs(p)) {
        1 -> 10; 2 -> 30; 3 -> 32; 4 -> 50; 5 -> 90; 6 -> 900; else -> 0
    }

    fun pseudoMoves(b: IntArray, white: Boolean): List<Pair<Int, Int>> {
        val out = mutableListOf<Pair<Int, Int>>()
        for (i in 0..63) {
            val p = b[i]
            if (p == 0 || (p > 0) != white) continue
            val r = i / 8; val c = i % 8
            when (abs(p)) {
                1 -> {
                    val dir = if (white) -1 else 1
                    val startRow = if (white) 6 else 1
                    val f1 = (r + dir) * 8 + c
                    if (r + dir in 0..7 && b[f1] == 0) {
                        out.add(i to f1)
                        val f2 = (r + dir * 2) * 8 + c
                        if (r == startRow && b[f2] == 0) out.add(i to f2)
                    }
                    for (dc in listOf(-1, 1)) {
                        val nr = r + dir; val nc = c + dc
                        if (nr in 0..7 && nc in 0..7) {
                            val target = b[nr * 8 + nc]
                            if (target != 0 && (target > 0) != white) out.add(i to (nr * 8 + nc))
                        }
                    }
                }
                2 -> {
                    val jumps = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
                    for ((dr, dc) in jumps) {
                        val nr = r + dr; val nc = c + dc
                        if (nr in 0..7 && nc in 0..7) {
                            val t = b[nr * 8 + nc]
                            if (t == 0 || (t > 0) != white) out.add(i to (nr * 8 + nc))
                        }
                    }
                }
                3, 4, 5 -> {
                    val dirs = mutableListOf<Pair<Int, Int>>()
                    if (abs(p) != 3) dirs.addAll(listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
                    if (abs(p) != 4) dirs.addAll(listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
                    for ((dr, dc) in dirs) {
                        var nr = r + dr; var nc = c + dc
                        while (nr in 0..7 && nc in 0..7) {
                            val ni = nr * 8 + nc
                            val t = b[ni]
                            if (t == 0) {
                                out.add(i to ni)
                            } else {
                                if ((t > 0) != white) out.add(i to ni)
                                break
                            }
                            nr += dr; nc += dc
                        }
                    }
                }
                6 -> {
                    for (dr in -1..1) for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val nr = r + dr; val nc = c + dc
                        if (nr in 0..7 && nc in 0..7) {
                            val t = b[nr * 8 + nc]
                            if (t == 0 || (t > 0) != white) out.add(i to (nr * 8 + nc))
                        }
                    }
                }
            }
        }
        return out
    }

    fun applyChessMove(b: IntArray, move: Pair<Int, Int>): IntArray {
        val next = b.copyOf()
        var piece = next[move.first]
        next[move.first] = 0
        val destRow = move.second / 8
        if (piece == 1 && destRow == 0) piece = 5
        if (piece == -1 && destRow == 7) piece = -5
        next[move.second] = piece
        return next
    }

    fun inCheck(b: IntArray, white: Boolean): Boolean {
        val kingIdx = b.indexOf(if (white) 6 else -6)
        if (kingIdx < 0) return true
        return pseudoMoves(b, !white).any { it.second == kingIdx }
    }

    fun legalChessMoves(b: IntArray, white: Boolean): List<Pair<Int, Int>> =
        pseudoMoves(b, white).filter { !inCheck(applyChessMove(b, it), white) }

    fun aiPickMove(b: IntArray): Pair<Int, Int>? {
        val moves = legalChessMoves(b, false)
        if (moves.isEmpty()) return null
        return moves.maxByOrNull { m ->
            val after = applyChessMove(b, m)
            val matScore = after.sumOf { if (it < 0) pieceValue(it) else -pieceValue(it) }
            val centerBonus = if (m.second / 8 in 3..4 && m.second % 8 in 3..4) 3 else 0
            matScore + centerBonus + Random.nextInt(3)
        }
    }

    var board by remember { mutableStateOf(initChess()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var status by remember { mutableIntStateOf(0) } // 0=playing, 1=player win, 2=cpu win, 3=draw

    val playerMoves = remember(board) { legalChessMoves(board, true) }

    fun reset() {
        board = initChess()
        selected = null
        score = 0
        status = 0
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "ساحة الشطرنج" else "Chess Arena",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "النقاط" else "SCORE", "$score", Modifier.weight(1f))
            HudStatPill(
                if (isArabic) "الحالة" else "STATUS",
                if (inCheck(board, true)) (if (isArabic) "كش ملك!" else "CHECK!") else (if (isArabic) "دورك" else "YOUR TURN"),
                Modifier.weight(1f)
            )
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, score)}", Modifier.weight(1f))
        }

        if (status != 0) {
            GameResultBanner(
                headline = when (status) {
                    1 -> if (isArabic) "كش مات! فزت!" else "Checkmate! You Win!"
                    2 -> if (isArabic) "فاز الكمبيوتر" else "Checkmate — CPU Wins"
                    else -> if (isArabic) "تعادل" else "Stalemate"
                },
                detail = "${if (isArabic) "النقاط" else "Score"}: $score",
                buttonLabel = if (isArabic) "مباراة جديدة" else "New Match",
                onAction = ::reset
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF1E293B),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                for (r in 0..7) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        for (c in 0..7) {
                            val idx = r * 8 + c
                            val piece = board[idx]
                            val isDark = (r + c) % 2 == 1
                            val isSel = selected == idx
                            val canMoveHere = selected != null && playerMoves.any { it.first == selected && it.second == idx }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(
                                        when {
                                            isSel -> ZunGold.copy(alpha = 0.65f)
                                            canMoveHere -> ZunEmerald.copy(alpha = 0.55f)
                                            isDark -> Color(0xFF475569)
                                            else -> Color(0xFFE2E8F0)
                                        }
                                    )
                                    .clickable(enabled = status == 0) {
                                        if (piece > 0 && playerMoves.any { it.first == idx }) {
                                            feedback.tap()
                                            selected = idx
                                        } else if (canMoveHere && selected != null) {
                                            val captured = board[idx]
                                            var next = applyChessMove(board, selected!! to idx)
                                            if (captured < 0) {
                                                score += pieceValue(captured)
                                                feedback.score()
                                            } else {
                                                feedback.tap()
                                            }
                                            selected = null
                                            val aiMove = aiPickMove(next)
                                            if (aiMove == null) {
                                                status = if (inCheck(next, false)) 1 else 3
                                                if (status == 1) {
                                                    score += 300
                                                    feedback.win()
                                                }
                                                onScoreUpdate(score)
                                            } else {
                                                next = applyChessMove(next, aiMove)
                                                val nextMoves = legalChessMoves(next, true)
                                                if (nextMoves.isEmpty()) {
                                                    status = if (inCheck(next, true)) 2 else 3
                                                    if (status == 2) feedback.lose()
                                                }
                                                onScoreUpdate(score)
                                            }
                                            board = next
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = pieceSymbol(piece),
                                    fontSize = 26.sp,
                                    color = if (piece > 0) Color(0xFF0F172A) else Color(0xFF020617)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 8. Backgammon (24-Point Interactive Dice + Bear-off vs AI)
@Composable
fun BackgammonGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    // Standard initial counts: >0 player moving 23 -> 0, <0 CPU moving 0 -> 23
    fun initPoints(): IntArray = IntArray(24).apply {
        this[23] = 2; this[12] = 5; this[7] = 3; this[5] = 5
        this[0] = -2; this[11] = -5; this[16] = -3; this[18] = -5
    }

    var points by remember { mutableStateOf(initPoints()) }
    var playerOff by remember { mutableIntStateOf(0) }
    var cpuOff by remember { mutableIntStateOf(0) }
    var dice by remember { mutableStateOf<List<Int>>(emptyList()) }
    var selectedPt by remember { mutableStateOf<Int?>(null) }
    var winner by remember { mutableStateOf<Int?>(null) }

    fun canPlayerBearOff(pts: IntArray): Boolean = (6..23).all { pts[it] <= 0 }

    fun validTargetsFrom(pts: IntArray, from: Int, die: Int): Int? {
        val target = from - die
        if (target >= 0) {
            return if (pts[target] >= -1) target else null
        }
        return if (canPlayerBearOff(pts)) -1 else null
    }

    fun cpuTurn(curPts: IntArray, curCpuOff: Int): Pair<IntArray, Int> {
        val pts = curPts.copyOf()
        var off = curCpuOff
        val d1 = Random.nextInt(1, 7)
        val d2 = Random.nextInt(1, 7)
        val rolls = if (d1 == d2) listOf(d1, d1, d1, d1) else listOf(d1, d2)
        for (die in rolls) {
            val fromCandidates = (0..23).filter { pts[it] < 0 }
            val canBear = (0..17).all { pts[it] >= 0 }
            var moved = false
            for (from in fromCandidates) {
                val target = from + die
                if (target < 24 && pts[target] <= 1) {
                    pts[from]++
                    if (pts[target] == 1) pts[target] = -1 else pts[target]--
                    moved = true
                    break
                } else if (target >= 24 && canBear) {
                    pts[from]++
                    off++
                    moved = true
                    break
                }
            }
            if (!moved) break
        }
        return pts to off
    }

    fun rollDice() {
        feedback.tap()
        val d1 = Random.nextInt(1, 7)
        val d2 = Random.nextInt(1, 7)
        dice = if (d1 == d2) listOf(d1, d1, d1, d1) else listOf(d1, d2)
        selectedPt = null
    }

    fun endTurnIfEmpty(nextPts: IntArray, nextOff: Int, nextDice: List<Int>) {
        if (nextOff >= 15) {
            points = nextPts; playerOff = nextOff; dice = emptyList()
            winner = 1; feedback.win(); onScoreUpdate(300 + (15 - cpuOff) * 20)
            return
        }
        val anyLegal = nextDice.any { d -> (0..23).any { nextPts[it] > 0 && validTargetsFrom(nextPts, it, d) != null } }
        if (nextDice.isEmpty() || !anyLegal) {
            val (afterCpu, newCpuOff) = cpuTurn(nextPts, cpuOff)
            points = afterCpu
            playerOff = nextOff
            cpuOff = newCpuOff
            dice = emptyList()
            selectedPt = null
            if (newCpuOff >= 15) {
                winner = 2; feedback.lose()
            }
        } else {
            points = nextPts
            playerOff = nextOff
            dice = nextDice
        }
    }

    fun reset() {
        points = initPoints()
        playerOff = 0
        cpuOff = 0
        dice = emptyList()
        selectedPt = null
        winner = null
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "طاولة الزهر" else "Backgammon",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "أُخرجت" else "YOU OFF", "$playerOff/15", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الخصم" else "CPU OFF", "$cpuOff/15", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "$bestScore", Modifier.weight(1f))
        }

        if (winner != null) {
            GameResultBanner(
                headline = if (winner == 1) (if (isArabic) "فزت بالطاولة!" else "Backgammon Win!") else (if (isArabic) "فاز الكمبيوتر" else "CPU Finished First"),
                detail = "${if (isArabic) "قطعك" else "You"}: $playerOff • ${if (isArabic) "الخصم" else "CPU"}: $cpuOff",
                buttonLabel = if (isArabic) "جولة جديدة" else "Play Again",
                onAction = ::reset
            )
        }

        // Top row (12..23) and bottom row (11 downTo 0)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF451A03),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.SpaceBetween) {
                @Composable
                fun pointStrip(indices: List<Int>) {
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        indices.forEach { idx ->
                            val count = points[idx]
                            val isSel = selectedPt == idx
                            val isValidDest = selectedPt != null && dice.any { validTargetsFrom(points, selectedPt!!, it) == idx }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(
                                        when {
                                            isSel -> ZunGold.copy(alpha = 0.45f)
                                            isValidDest -> ZunEmerald.copy(alpha = 0.45f)
                                            idx % 2 == 0 -> Color(0xFF78350F)
                                            else -> Color(0xFF292524)
                                        },
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable(enabled = winner == null && dice.isNotEmpty()) {
                                        if (isValidDest && selectedPt != null) {
                                            val usedDie = selectedPt!! - idx
                                            val next = points.copyOf()
                                            next[selectedPt!!]--
                                            if (next[idx] == -1) next[idx] = 1 else next[idx]++
                                            feedback.score()
                                            val remDice = dice.toMutableList().apply { remove(usedDie) }
                                            selectedPt = null
                                            endTurnIfEmpty(next, playerOff, remDice)
                                        } else if (count > 0) {
                                            feedback.tap()
                                            selectedPt = if (isSel) null else idx
                                        }
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("${idx + 1}", fontSize = 9.sp, color = Color.White.copy(alpha = 0.55f))
                                if (count != 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(if (count > 0) ZunGold else ZunCoral),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${abs(count)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                }
                            }
                        }
                    }
                }
                pointStrip((12..23).toList())
                Spacer(Modifier.height(8.dp))
                pointStrip((11 downTo 0).toList())
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (dice.isEmpty()) {
                Button(
                    onClick = ::rollDice,
                    enabled = winner == null,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (isArabic) "ارمِ النرد 🎲" else "Roll Dice 🎲")
                }
            } else {
                Text(
                    text = (if (isArabic) "النرد: " else "Dice: ") + dice.joinToString(" • "),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                val canBearSel = selectedPt != null && dice.any { validTargetsFrom(points, selectedPt!!, it) == -1 }
                if (canBearSel) {
                    Button(onClick = {
                        val die = dice.first { validTargetsFrom(points, selectedPt!!, it) == -1 }
                        val next = points.copyOf()
                        next[selectedPt!!]--
                        feedback.score()
                        val remDice = dice.toMutableList().apply { remove(die) }
                        selectedPt = null
                        endTurnIfEmpty(next, playerOff + 1, remDice)
                    }) {
                        Text(if (isArabic) "إخراج القطعة" else "Bear Off")
                    }
                }
            }
        }
    }
}

// 9. Dominoes (Double-6 Chain Match vs AI)
@Composable
fun DominoesGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    data class Tile(val a: Int, val b: Int)

    fun shuffledDeck(): MutableList<Tile> {
        val list = mutableListOf<Tile>()
        for (i in 0..6) for (j in i..6) list.add(Tile(i, j))
        list.shuffle()
        return list
    }

    var playerHand by remember { mutableStateOf(listOf<Tile>()) }
    var cpuHand by remember { mutableStateOf(listOf<Tile>()) }
    var boneyard by remember { mutableStateOf(listOf<Tile>()) }
    var chain by remember { mutableStateOf(listOf<Tile>()) }
    var statusText by remember { mutableStateOf("") }
    var winner by remember { mutableStateOf<Int?>(null) }

    fun dealNew() {
        val d = shuffledDeck()
        playerHand = d.take(7)
        cpuHand = d.drop(7).take(7)
        boneyard = d.drop(14)
        chain = emptyList()
        winner = null
        statusText = if (isArabic) "العب أي قطعة دومينو للبدء" else "Tap any domino tile to start"
    }

    remember { dealNew(); true }

    fun canPlay(t: Tile, curChain: List<Tile>): Boolean {
        if (curChain.isEmpty()) return true
        val leftEnd = curChain.first().a
        val rightEnd = curChain.last().b
        return t.a == leftEnd || t.b == leftEnd || t.a == rightEnd || t.b == rightEnd
    }

    fun placeTile(t: Tile, curChain: List<Tile>): List<Tile> {
        if (curChain.isEmpty()) return listOf(t)
        val leftEnd = curChain.first().a
        val rightEnd = curChain.last().b
        return when {
            t.b == leftEnd -> listOf(t) + curChain
            t.a == leftEnd -> listOf(Tile(t.b, t.a)) + curChain
            t.a == rightEnd -> curChain + t
            else -> curChain + Tile(t.b, t.a)
        }
    }

    fun cpuMove(curChain: List<Tile>, curCpu: List<Tile>, curYard: List<Tile>) {
        var cChain = curChain
        val cHand = curCpu.toMutableList()
        val yard = curYard.toMutableList()
        var playable = cHand.firstOrNull { canPlay(it, cChain) }
        while (playable == null && yard.isNotEmpty()) {
            cHand.add(yard.removeAt(0))
            playable = cHand.firstOrNull { canPlay(it, cChain) }
        }
        if (playable != null) {
            cHand.remove(playable)
            cChain = placeTile(playable, cChain)
            statusText = if (isArabic) "لعب الخصم [${playable.a}|${playable.b}]" else "CPU played [${playable.a}|${playable.b}]"
        } else {
            statusText = if (isArabic) "الخصم مرر الدور" else "CPU passed turn"
        }
        chain = cChain
        cpuHand = cHand
        boneyard = yard
        if (cHand.isEmpty()) {
            winner = 2
            feedback.lose()
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "الدومينو الكلاسيكية" else "Dominoes",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::dealNew
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "قطعك" else "YOURS", "${playerHand.size}", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الخصم" else "CPU", "${cpuHand.size}", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الاحتياط" else "YARD", "${boneyard.size}", Modifier.weight(1f))
        }

        if (winner != null) {
            val pts = cpuHand.sumOf { it.a + it.b } * 10 + 100
            GameResultBanner(
                headline = if (winner == 1) (if (isArabic) "فزت بالدومينو!" else "Domino Victory!") else (if (isArabic) "انتهت الجولة" else "CPU Won Round"),
                detail = if (winner == 1) "${if (isArabic) "نقاطك" else "Points"}: $pts" else "",
                buttonLabel = if (isArabic) "جولة جديدة" else "New Round",
                onAction = ::dealNew
            )
        }

        Text(statusText, style = MaterialTheme.typography.bodySmall, color = ZunCyanBright)

        // Chain strip
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF064E3B),
            modifier = Modifier.fillMaxWidth().height(110.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                chain.forEach { t ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.5.dp, Color(0xFF0F172A))
                    ) {
                        Text(
                            text = " ${t.a} | ${t.b} ",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        // Player hand
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            playerHand.forEach { t ->
                val ok = winner == null && canPlay(t, chain)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ok) ZunGold else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(width = 60.dp, height = 88.dp)
                        .clickable(enabled = ok) {
                            feedback.tap()
                            val nextHand = playerHand.toMutableList().apply { remove(t) }
                            val nextChain = placeTile(t, chain)
                            playerHand = nextHand
                            chain = nextChain
                            if (nextHand.isEmpty()) {
                                val pts = cpuHand.sumOf { it.a + it.b } * 10 + 100
                                winner = 1
                                feedback.win()
                                onScoreUpdate(pts)
                            } else {
                                cpuMove(nextChain, cpuHand, boneyard)
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text("${t.a}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.Black)
                        Box(Modifier.fillMaxWidth(0.7f).height(2.dp).background(Color.Black.copy(alpha = 0.4f)))
                        Text("${t.b}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.Black)
                    }
                }
            }
        }

        if (winner == null && playerHand.none { canPlay(it, chain) }) {
            Button(
                onClick = {
                    feedback.tap()
                    if (boneyard.isNotEmpty()) {
                        playerHand = playerHand + boneyard.first()
                        boneyard = boneyard.drop(1)
                    } else {
                        cpuMove(chain, cpuHand, boneyard)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (boneyard.isNotEmpty()) (if (isArabic) "اسحب من الاحتياطي" else "Draw from Boneyard")
                    else (if (isArabic) "تمرير الدور" else "Pass Turn")
                )
            }
        }
    }
}
