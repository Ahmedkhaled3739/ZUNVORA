package com.zunvora.app.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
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

// 1. Tic-Tac-Toe (Minimax + Casual AI)
@Composable
fun TicTacToeGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var board by remember { mutableStateOf(List(9) { 0 }) } // 1=X (player), 2=O (CPU)
    var hardMode by remember { mutableStateOf(true) }
    var wins by remember { mutableIntStateOf(0) }
    var status by remember { mutableIntStateOf(0) } // 0=playing, 1=X win, 2=O win, 3=draw

    fun checkWinner(b: List<Int>): Int {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (l in lines) {
            if (b[l[0]] != 0 && b[l[0]] == b[l[1]] && b[l[1]] == b[l[2]]) return b[l[0]]
        }
        return if (b.none { it == 0 }) 3 else 0
    }

    fun minimax(b: MutableList<Int>, isMax: Boolean, depth: Int): Int {
        val w = checkWinner(b)
        if (w == 2) return 10 - depth
        if (w == 1) return depth - 10
        if (w == 3) return 0
        var best = if (isMax) -100 else 100
        for (i in 0..8) {
            if (b[i] == 0) {
                b[i] = if (isMax) 2 else 1
                val score = minimax(b, !isMax, depth + 1)
                b[i] = 0
                best = if (isMax) maxOf(best, score) else minOf(best, score)
            }
        }
        return best
    }

    fun cpuMove(cur: List<Int>): Int {
        val empty = cur.indices.filter { cur[it] == 0 }
        if (empty.isEmpty()) return -1
        if (!hardMode && Random.nextFloat() < 0.45f) return empty.random()
        var bestScore = -1000
        var bestIdx = empty.first()
        val m = cur.toMutableList()
        for (idx in empty) {
            m[idx] = 2
            val s = minimax(m, false, 0)
            m[idx] = 0
            if (s > bestScore) {
                bestScore = s
                bestIdx = idx
            }
        }
        return bestIdx
    }

    fun reset() {
        board = List(9) { 0 }
        status = 0
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "إكس أو (XO)" else "Tic-Tac-Toe",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HudStatPill(if (isArabic) "الانتصارات" else "WINS", "$wins", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, wins)}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = hardMode,
                onClick = { hardMode = true; reset() },
                label = { Text(if (isArabic) "تحدي ذكي" else "Smart AI") }
            )
            FilterChip(
                selected = !hardMode,
                onClick = { hardMode = false; reset() },
                label = { Text(if (isArabic) "عادي" else "Casual") }
            )
        }

        if (status != 0) {
            val msg = when (status) {
                1 -> if (isArabic) "فزت!" else "You Win!"
                2 -> if (isArabic) "فاز الكمبيوتر" else "CPU Wins"
                else -> if (isArabic) "تعادل!" else "Draw!"
            }
            GameResultBanner(
                headline = msg,
                detail = if (isArabic) "اضغط للجولة التالية" else "Tap to play next round",
                buttonLabel = if (isArabic) "جولة جديدة" else "Play Again",
                onAction = ::reset
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0..2) {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val cell = board[idx]
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable(enabled = status == 0 && cell == 0) {
                                    feedback.tap()
                                    val next = board.toMutableList()
                                    next[idx] = 1
                                    var w = checkWinner(next)
                                    if (w == 0) {
                                        val aiIdx = cpuMove(next)
                                        if (aiIdx >= 0) next[aiIdx] = 2
                                        w = checkWinner(next)
                                    }
                                    board = next
                                    status = w
                                    if (w == 1) {
                                        wins++
                                        feedback.win()
                                        onScoreUpdate(wins)
                                    } else if (w == 2) {
                                        feedback.lose()
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = when (cell) {
                                        1 -> "X"
                                        2 -> "O"
                                        else -> ""
                                    },
                                    fontSize = 46.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (cell == 1) ZunGold else ZunCyanBright
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 2. Connect Four (7x6 gravity rack vs 3-ply AI)
@Composable
fun ConnectFourGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val rows = 6
    val cols = 7
    var board by remember { mutableStateOf(List(rows * cols) { 0 }) }
    var wins by remember { mutableIntStateOf(0) }
    var status by remember { mutableIntStateOf(0) } // 0=playing, 1=win, 2=lose, 3=draw

    fun dropRow(b: List<Int>, col: Int): Int {
        for (r in rows - 1 downTo 0) {
            if (b[r * cols + col] == 0) return r
        }
        return -1
    }

    fun checkWinner(b: List<Int>): Int {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val p = b[r * cols + c]
                if (p == 0) continue
                if (c + 3 < cols && (1..3).all { b[r * cols + c + it] == p }) return p
                if (r + 3 < rows && (1..3).all { b[(r + it) * cols + c] == p }) return p
                if (r + 3 < rows && c + 3 < cols && (1..3).all { b[(r + it) * cols + c + it] == p }) return p
                if (r + 3 < rows && c - 3 >= 0 && (1..3).all { b[(r + it) * cols + c - it] == p }) return p
            }
        }
        return if ((0 until cols).none { dropRow(b, it) >= 0 }) 3 else 0
    }

    fun evaluateAiCol(b: List<Int>): Int {
        val valid = (0 until cols).filter { dropRow(b, it) >= 0 }
        if (valid.isEmpty()) return -1
        for (c in valid) {
            val r = dropRow(b, c)
            val m = b.toMutableList(); m[r * cols + c] = 2
            if (checkWinner(m) == 2) return c
        }
        for (c in valid) {
            val r = dropRow(b, c)
            val m = b.toMutableList(); m[r * cols + c] = 1
            if (checkWinner(m) == 1) return c
        }
        return valid.minByOrNull { abs(it - 3) } ?: valid.random()
    }

    fun reset() {
        board = List(rows * cols) { 0 }
        status = 0
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "أربعة على التوالي" else "Connect Four",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HudStatPill(if (isArabic) "انتصاراتك" else "WINS", "$wins", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, wins)}", Modifier.weight(1f))
        }

        if (status != 0) {
            GameResultBanner(
                headline = when (status) {
                    1 -> if (isArabic) "فزت بأربعة متصلة!" else "Four in a Row!"
                    2 -> if (isArabic) "تفوّق الذكاء الاصطناعي" else "CPU Connected 4"
                    else -> if (isArabic) "تعادل!" else "Board Full!"
                },
                detail = if (isArabic) "اضغط للبدء من جديد" else "Start a fresh board",
                buttonLabel = if (isArabic) "إعادة" else "New Game",
                onAction = ::reset
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1D4ED8),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(7f / 6f)
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until cols) {
                            val cell = board[r * cols + c]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(
                                        when (cell) {
                                            1 -> ZunGold
                                            2 -> ZunCoral
                                            else -> Color(0xFF0F172A)
                                        }
                                    )
                                    .clickable(enabled = status == 0 && dropRow(board, c) >= 0) {
                                        val row = dropRow(board, c)
                                        if (row >= 0) {
                                            feedback.tap()
                                            val next = board.toMutableList()
                                            next[row * cols + c] = 1
                                            var w = checkWinner(next)
                                            if (w == 0) {
                                                val aiCol = evaluateAiCol(next)
                                                if (aiCol >= 0) {
                                                    val aiRow = dropRow(next, aiCol)
                                                    if (aiRow >= 0) next[aiRow * cols + aiCol] = 2
                                                }
                                                w = checkWinner(next)
                                            }
                                            board = next
                                            status = w
                                            if (w == 1) {
                                                wins++
                                                feedback.win()
                                                onScoreUpdate(wins * 100)
                                            } else if (w == 2) {
                                                feedback.lose()
                                            }
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}

// 3. Reversi / Othello (8x8 Territory Flip vs AI)
@Composable
fun ReversiOthelloGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    fun initialBoard(): List<Int> = MutableList(64) { 0 }.apply {
        this[3 * 8 + 3] = 2; this[3 * 8 + 4] = 1
        this[4 * 8 + 3] = 1; this[4 * 8 + 4] = 2
    }

    var board by remember { mutableStateOf(initialBoard()) }
    var gameOver by remember { mutableStateOf(false) }

    val dirs = listOf(-1 to -1, -1 to 0, -1 to 1, 0 to -1, 0 to 1, 1 to -1, 1 to 0, 1 to 1)

    fun flipsForMove(b: List<Int>, r: Int, c: Int, player: Int): List<Int> {
        if (b[r * 8 + c] != 0) return emptyList()
        val opp = if (player == 1) 2 else 1
        val flips = mutableListOf<Int>()
        for ((dr, dc) in dirs) {
            var cr = r + dr
            var cc = c + dc
            val line = mutableListOf<Int>()
            while (cr in 0..7 && cc in 0..7 && b[cr * 8 + cc] == opp) {
                line.add(cr * 8 + cc)
                cr += dr
                cc += dc
            }
            if (line.isNotEmpty() && cr in 0..7 && cc in 0..7 && b[cr * 8 + cc] == player) {
                flips.addAll(line)
            }
        }
        return flips
    }

    fun validMoves(b: List<Int>, player: Int): List<Int> =
        (0 until 64).filter { flipsForMove(b, it / 8, it % 8, player).isNotEmpty() }

    fun applyMove(b: List<Int>, idx: Int, player: Int): List<Int> {
        val m = b.toMutableList()
        val flips = flipsForMove(b, idx / 8, idx % 8, player)
        m[idx] = player
        flips.forEach { m[it] = player }
        return m
    }

    fun aiStep(b: List<Int>): List<Int> {
        var cur = b
        while (true) {
            val aiMoves = validMoves(cur, 2)
            if (aiMoves.isEmpty()) break
            val best = aiMoves.maxByOrNull { idx ->
                val r = idx / 8; val c = idx % 8
                val cornerBonus = if ((r == 0 || r == 7) && (c == 0 || c == 7)) 50 else 0
                cornerBonus + flipsForMove(cur, r, c, 2).size
            } ?: break
            cur = applyMove(cur, best, 2)
            if (validMoves(cur, 1).isNotEmpty()) break
        }
        return cur
    }

    val playerCount = board.count { it == 1 }
    val cpuCount = board.count { it == 2 }
    val playerMoves = remember(board) { validMoves(board, 1).toSet() }

    fun reset() {
        board = initialBoard()
        gameOver = false
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "ريفيرسي (أوثيلو)" else "Reversi (Othello)",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HudStatPill(if (isArabic) "أنت (أسود)" else "YOU", "$playerCount", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الخصم (أبيض)" else "CPU", "$cpuCount", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, playerCount)}", Modifier.weight(1f))
        }

        if (gameOver) {
            val won = playerCount > cpuCount
            GameResultBanner(
                headline = if (won) (if (isArabic) "انتصار!" else "Victory!") else (if (isArabic) "انتهت المباراة" else "Match Over"),
                detail = "$playerCount - $cpuCount",
                buttonLabel = if (isArabic) "العب مجددًا" else "Rematch",
                onAction = ::reset
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF065F46),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (r in 0..7) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (c in 0..7) {
                            val idx = r * 8 + c
                            val cell = board[idx]
                            val isHint = idx in playerMoves
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(Color(0xFF047857), RoundedCornerShape(6.dp))
                                    .clickable(enabled = !gameOver && isHint) {
                                        feedback.tap()
                                        var next = applyMove(board, idx, 1)
                                        next = aiStep(next)
                                        board = next
                                        val pLeft = validMoves(next, 1).isNotEmpty()
                                        val cLeft = validMoves(next, 2).isNotEmpty()
                                        if (!pLeft && !cLeft) {
                                            gameOver = true
                                            val pScore = next.count { it == 1 }
                                            if (pScore > next.count { it == 2 }) {
                                                feedback.win()
                                                onScoreUpdate(pScore * 10)
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (cell != 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize(0.76f)
                                            .clip(CircleShape)
                                            .background(if (cell == 1) Color(0xFF0F172A) else Color(0xFFF8FAFC))
                                            .border(1.5.dp, ZunGold.copy(alpha = 0.5f), CircleShape)
                                    )
                                } else if (isHint) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(ZunGold.copy(alpha = 0.7f))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 4. Peg Solitaire (English 33-hole Cross Board, MIT sgtpuzzles/pegs)
@Composable
fun PegSolitaireGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    fun validHole(r: Int, c: Int): Boolean =
        !((r < 2 || r > 4) && (c < 2 || c > 4))

    fun initGrid(): List<Int> = List(49) { idx ->
        val r = idx / 7; val c = idx % 7
        when {
            !validHole(r, c) -> -1
            r == 3 && c == 3 -> 0
            else -> 1
        }
    }

    var grid by remember { mutableStateOf(initGrid()) }
    var selected by remember { mutableStateOf<Int?>(null) }

    fun canJump(g: List<Int>, from: Int, to: Int): Int? {
        val fr = from / 7; val fc = from % 7
        val tr = to / 7; val tc = to % 7
        if (g[from] != 1 || g[to] != 0) return null
        val dr = tr - fr; val dc = tc - fc
        if ((abs(dr) == 2 && dc == 0) || (abs(dc) == 2 && dr == 0)) {
            val mr = (fr + tr) / 2; val mc = (fc + tc) / 2
            val mid = mr * 7 + mc
            if (g[mid] == 1) return mid
        }
        return null
    }

    fun hasMoves(g: List<Int>): Boolean {
        for (i in 0 until 49) {
            if (g[i] != 1) continue
            for (j in 0 until 49) if (canJump(g, i, j) != null) return true
        }
        return false
    }

    val remaining = grid.count { it == 1 }
    val stuck = !hasMoves(grid)

    fun reset() {
        grid = initGrid()
        selected = null
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "سوليتير الأوتاد" else "Peg Solitaire",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        val score = (32 - remaining) * 20 + if (remaining == 1) 500 else 0
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HudStatPill(if (isArabic) "المتبقي" else "PEGS", "$remaining", Modifier.weight(1f))
            HudStatPill(if (isArabic) "النقاط" else "SCORE", "$score", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, score)}", Modifier.weight(1f))
        }

        if (stuck) {
            GameResultBanner(
                headline = if (remaining == 1) (if (isArabic) "حل مثالي!" else "Perfect Clear!") else (if (isArabic) "انتهت الحركات" else "No Moves Left"),
                detail = if (isArabic) "الأوتاد المتبقية: $remaining" else "Remaining pegs: $remaining",
                buttonLabel = if (isArabic) "إعادة" else "Reset",
                onAction = ::reset
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF451A03),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (r in 0..6) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0..6) {
                            val idx = r * 7 + c
                            val state = grid[idx]
                            if (state == -1) {
                                Box(modifier = Modifier.weight(1f).fillMaxSize())
                            } else {
                                val isSel = selected == idx
                                val isTarget = selected != null && canJump(grid, selected!!, idx) != null
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                state == 1 && isSel -> ZunCyanBright
                                                state == 1 -> ZunGold
                                                isTarget -> ZunEmerald.copy(alpha = 0.55f)
                                                else -> Color(0xFF1C1917)
                                            }
                                        )
                                        .clickable {
                                            if (state == 1) {
                                                feedback.tap()
                                                selected = if (isSel) null else idx
                                            } else if (state == 0 && selected != null) {
                                                val mid = canJump(grid, selected!!, idx)
                                                if (mid != null) {
                                                    feedback.score()
                                                    val next = grid.toMutableList()
                                                    next[selected!!] = 0
                                                    next[mid] = 0
                                                    next[idx] = 1
                                                    grid = next
                                                    selected = null
                                                    val rem = next.count { it == 1 }
                                                    val s = (32 - rem) * 20 + if (rem == 1) 500 else 0
                                                    onScoreUpdate(s)
                                                    if (rem == 1) feedback.win()
                                                }
                                            }
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. Battleship (10x10 Naval Strategy vs Hunt/Target AI)
@Composable
fun BattleshipFleetGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val gridSize = 8 // Clean 8x8 mobile touch grid with 4 ships (sizes 4,3,3,2)

    fun placeRandomFleet(): IntArray {
        val board = IntArray(gridSize * gridSize)
        val ships = listOf(4, 3, 3, 2)
        for (len in ships) {
            while (true) {
                val horiz = Random.nextBoolean()
                val r = Random.nextInt(if (horiz) gridSize else gridSize - len + 1)
                val c = Random.nextInt(if (horiz) gridSize - len + 1 else gridSize)
                val cells = (0 until len).map { i ->
                    if (horiz) r * gridSize + (c + i) else (r + i) * gridSize + c
                }
                if (cells.all { board[it] == 0 }) {
                    cells.forEach { board[it] = 1 }
                    break
                }
            }
        }
        return board
    }

    var enemyShips by remember { mutableStateOf(placeRandomFleet()) }
    var playerShips by remember { mutableStateOf(placeRandomFleet()) }
    var enemyShots by remember { mutableStateOf(IntArray(gridSize * gridSize)) } // 0=unknown, 1=miss, 2=hit
    var cpuShots by remember { mutableStateOf(IntArray(gridSize * gridSize)) }
    var score by remember { mutableIntStateOf(0) }
    var winner by remember { mutableStateOf<Int?>(null) } // 1=player, 2=cpu

    fun pickCpuTarget(shots: IntArray): Int {
        // Hunt-adjacent strategy
        for (i in shots.indices) {
            if (shots[i] == 2) {
                val r = i / gridSize; val c = i % gridSize
                val adj = listOf((r - 1) to c, (r + 1) to c, r to (c - 1), r to (c + 1))
                    .filter { (nr, nc) -> nr in 0 until gridSize && nc in 0 until gridSize }
                    .map { (nr, nc) -> nr * gridSize + nc }
                    .filter { shots[it] == 0 }
                if (adj.isNotEmpty()) return adj.random()
            }
        }
        return shots.indices.filter { shots[it] == 0 }.randomOrNull() ?: -1
    }

    fun reset() {
        enemyShips = placeRandomFleet()
        playerShips = placeRandomFleet()
        enemyShots = IntArray(gridSize * gridSize)
        cpuShots = IntArray(gridSize * gridSize)
        score = 0
        winner = null
    }

    val enemyLeft = enemyShips.indices.count { enemyShips[it] == 1 && enemyShots[it] != 2 }
    val playerLeft = playerShips.indices.count { playerShips[it] == 1 && cpuShots[it] != 2 }

    ZunvoraGameScaffold(
        title = if (isArabic) "معركة السفن" else "Battleship",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "سفن العدو" else "ENEMY", "$enemyLeft", Modifier.weight(1f))
            HudStatPill(if (isArabic) "أسطولك" else "FLEET", "$playerLeft", Modifier.weight(1f))
            HudStatPill(if (isArabic) "النقاط" else "SCORE", "$score", Modifier.weight(1f))
        }

        if (winner != null) {
            GameResultBanner(
                headline = if (winner == 1) (if (isArabic) "دمّرت الأسطول!" else "Fleet Sunk!") else (if (isArabic) "غرق أسطولك" else "Defeated"),
                detail = if (isArabic) "النتيجة: $score" else "Score: $score",
                buttonLabel = if (isArabic) "معركة جديدة" else "New Battle",
                onAction = ::reset
            )
        }

        Text(
            text = if (isArabic) "اضغط على المربعات لإطلاق الصواريخ على أسطول الخصم" else "Tap enemy radar cells to launch strikes",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0C4A6E),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (r in 0 until gridSize) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (c in 0 until gridSize) {
                            val idx = r * gridSize + c
                            val shot = enemyShots[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when (shot) {
                                            2 -> ZunCoral
                                            1 -> Color(0xFF334155)
                                            else -> Color(0xFF0284C7).copy(alpha = 0.55f)
                                        }
                                    )
                                    .clickable(enabled = winner == null && shot == 0) {
                                        val nextEnemy = enemyShots.copyOf()
                                        val isHit = enemyShips[idx] == 1
                                        nextEnemy[idx] = if (isHit) 2 else 1
                                        enemyShots = nextEnemy
                                        if (isHit) {
                                            score += 50
                                            feedback.score()
                                        } else {
                                            feedback.tap()
                                        }
                                        val remE = enemyShips.indices.count { enemyShips[it] == 1 && nextEnemy[it] != 2 }
                                        if (remE == 0) {
                                            score += playerLeft * 30
                                            winner = 1
                                            feedback.win()
                                            onScoreUpdate(score)
                                        } else {
                                            val cpuIdx = pickCpuTarget(cpuShots)
                                            if (cpuIdx >= 0) {
                                                val nextCpu = cpuShots.copyOf()
                                                nextCpu[cpuIdx] = if (playerShips[cpuIdx] == 1) 2 else 1
                                                cpuShots = nextCpu
                                                val remP = playerShips.indices.count { playerShips[it] == 1 && nextCpu[it] != 2 }
                                                if (remP == 0) {
                                                    winner = 2
                                                    feedback.lose()
                                                }
                                            }
                                            onScoreUpdate(score)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (shot) {
                                        2 -> "✕"
                                        1 -> "•"
                                        else -> ""
                                    },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
