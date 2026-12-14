package com.zunvora.app.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zunvora.app.ui.LocalZunvoraFeedback
import com.zunvora.app.ui.theme.ZunCoral
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunEmerald
import com.zunvora.app.ui.theme.ZunGold
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.pow
import kotlin.random.Random

// 1. 15 Puzzle (3x3, 4x4, 5x5 mathematically guaranteed solvable + Room auto-save)
@Composable
fun FifteenPuzzleGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    savedStateJson: String?,
    onSaveState: (String, String) -> Unit,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var gridSize by remember { mutableIntStateOf(4) }
    var tiles by remember { mutableStateOf(emptyList<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }

    fun isSolvable(list: List<Int>, n: Int): Boolean {
        var inversions = 0
        for (i in list.indices) {
            if (list[i] == 0) continue
            for (j in i + 1 until list.size) {
                if (list[j] != 0 && list[i] > list[j]) inversions++
            }
        }
        val blankIdx = list.indexOf(0)
        val blankRowFromBottom = n - (blankIdx / n)
        return if (n % 2 == 1) {
            inversions % 2 == 0
        } else {
            if (blankRowFromBottom % 2 == 0) inversions % 2 == 1 else inversions % 2 == 0
        }
    }

    fun isSolvedList(list: List<Int>): Boolean {
        if (list.isEmpty() || list.last() != 0) return false
        for (i in 0 until list.size - 1) {
            if (list[i] != i + 1) return false
        }
        return true
    }

    fun newBoard(n: Int) {
        val goal = (1 until n * n).toMutableList().apply { add(0) }
        var shuffled = goal.toMutableList()
        do {
            shuffled.shuffle()
        } while (!isSolvable(shuffled, n) || isSolvedList(shuffled))
        gridSize = n
        tiles = shuffled
        moves = 0
        elapsedSec = 0
        solved = false
    }

    fun persist(t: List<Int>, n: Int, m: Int, sec: Int) {
        val obj = JSONObject()
        obj.put("size", n)
        obj.put("moves", m)
        obj.put("sec", sec)
        obj.put("tiles", JSONArray(t))
        val summary = if (isArabic) "حركات: $m (${n}x$n)" else "Moves: $m (${n}x$n)"
        onSaveState(obj.toString(), summary)
    }

    LaunchedEffect(Unit) {
        var loaded = false
        if (!savedStateJson.isNullOrBlank()) {
            runCatching {
                val obj = JSONObject(savedStateJson)
                val n = obj.optInt("size", 4).coerceIn(3, 5)
                val arr = obj.getJSONArray("tiles")
                if (arr.length() == n * n) {
                    val list = List(arr.length()) { arr.getInt(it) }
                    if (isSolvable(list, n) && !isSolvedList(list)) {
                        gridSize = n
                        tiles = list
                        moves = obj.optInt("moves", 0)
                        elapsedSec = obj.optInt("sec", 0)
                        solved = false
                        loaded = true
                    }
                }
            }
        }
        if (!loaded) newBoard(4)
    }

    LaunchedEffect(solved, gridSize, tiles.size) {
        while (!solved && tiles.isNotEmpty()) {
            delay(1000)
            elapsedSec++
        }
    }

    fun tapTile(index: Int) {
        if (solved || tiles.isEmpty()) return
        val blank = tiles.indexOf(0)
        val r1 = index / gridSize
        val c1 = index % gridSize
        val r2 = blank / gridSize
        val c2 = blank % gridSize
        if (abs(r1 - r2) + abs(c1 - c2) == 1) {
            val next = tiles.toMutableList()
            next[blank] = next[index]
            next[index] = 0
            tiles = next
            moves++
            feedback.action()
            if (isSolvedList(next)) {
                solved = true
                feedback.win()
                val score = (gridSize * 500 - moves * 3 - elapsedSec).coerceAtLeast(100)
                onScoreUpdate(score)
                persist(next, gridSize, moves, elapsedSec)
            } else {
                persist(next, gridSize, moves, elapsedSec)
            }
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "لغز الـ 15 رقم" else "15 Puzzle",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { newBoard(gridSize) }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3, 4, 5).forEach { n ->
                FilterChip(
                    selected = gridSize == n,
                    onClick = {
                        feedback.tap()
                        newBoard(n)
                    },
                    label = { Text("${n}x$n") }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HudStatPill(
                label = if (isArabic) "الحركات" else "Moves",
                value = "$moves",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الوقت" else "Time",
                value = "${elapsedSec}s",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (solved) {
            GameResultBanner(
                headline = if (isArabic) "أحسنت! تم حل اللوحة" else "Board Solved!",
                detail = if (isArabic) "أنهيتها في $moves حركة" else "Completed in $moves moves ($elapsedSec s)",
                buttonLabel = if (isArabic) "جولة جديدة" else "New Board",
                onAction = { newBoard(gridSize) }
            )
        }

        if (tiles.size == gridSize * gridSize) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (r in 0 until gridSize) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0 until gridSize) {
                                val idx = r * gridSize + c
                                val num = tiles[idx]
                                val correct = num == idx + 1
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                num == 0 -> Color.Transparent
                                                correct -> ZunEmerald.copy(alpha = 0.25f)
                                                else -> MaterialTheme.colorScheme.surface
                                            }
                                        )
                                        .border(
                                            width = if (num == 0) 0.dp else 1.5.dp,
                                            color = if (num == 0) Color.Transparent else if (correct) ZunEmerald else ZunCyanBright.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable(enabled = num != 0) { tapTile(idx) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (num != 0) {
                                        Text(
                                            text = "$num",
                                            fontWeight = FontWeight.Black,
                                            fontSize = if (gridSize == 5) 18.sp else 24.sp,
                                            color = if (correct) ZunEmerald else MaterialTheme.colorScheme.onSurface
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
}

// 2. Lights Out (Guaranteed solvable via reverse toggle generation)
@Composable
fun LightsOutGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var size by remember { mutableIntStateOf(5) }
    var grid by remember { mutableStateOf(List(25) { false }) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    fun toggleCell(board: MutableList<Boolean>, r: Int, c: Int, n: Int) {
        val dirs = listOf(0 to 0, -1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in dirs) {
            val nr = r + dr
            val nc = c + dc
            if (nr in 0 until n && nc in 0 until n) {
                val i = nr * n + nc
                board[i] = !board[i]
            }
        }
    }

    fun newLevel(n: Int) {
        val board = MutableList(n * n) { false }
        repeat(n * 2 + 2) {
            val r = Random.nextInt(n)
            val c = Random.nextInt(n)
            toggleCell(board, r, c, n)
        }
        if (board.none { it }) toggleCell(board, n / 2, n / 2, n)
        size = n
        grid = board
        moves = 0
        won = false
    }

    LaunchedEffect(Unit) { newLevel(5) }

    ZunvoraGameScaffold(
        title = if (isArabic) "إطفاء الأنوار" else "Lights Out",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { newLevel(size) }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(4, 5).forEach { n ->
                FilterChip(
                    selected = size == n,
                    onClick = {
                        feedback.tap()
                        newLevel(n)
                    },
                    label = { Text("${n}x$n") }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "المصابيح المضاءة" else "Lit",
                value = "${grid.count { it }}",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الضغطات" else "Taps",
                value = "$moves",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (won) {
            GameResultBanner(
                headline = if (isArabic) "انطفأت جميع الأنوار!" else "All Lights Off!",
                detail = if (isArabic) "أتممت المرحلة في $moves ضغطة" else "Solved in $moves taps",
                buttonLabel = if (isArabic) "لوحة جديدة" else "Next Puzzle",
                onAction = { newLevel(size) }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0A1120),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0 until size) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until size) {
                            val on = grid.getOrElse(r * size + c) { false }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (on) ZunGold else Color(0xFF1E293B))
                                    .border(
                                        1.5.dp,
                                        if (on) Color.White.copy(alpha = 0.7f) else Color(0xFF334155),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable(enabled = !won) {
                                        val next = grid.toMutableList()
                                        toggleCell(next, r, c, size)
                                        grid = next
                                        moves++
                                        feedback.tap()
                                        if (next.none { it }) {
                                            won = true
                                            feedback.win()
                                            onScoreUpdate((size * 120 - moves * 4).coerceAtLeast(50))
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (on) Color.White else Color(0xFF475569))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. Tower of Hanoi (3–6 discs)
@Composable
fun TowerOfHanoiGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var discCount by remember { mutableIntStateOf(4) }
    var pegs by remember { mutableStateOf(listOf<List<Int>>(emptyList(), emptyList(), emptyList())) }
    var selectedPeg by remember { mutableStateOf<Int?>(null) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    val discColors = listOf(ZunCoral, ZunGold, ZunEmerald, ZunCyanBright, Color(0xFFA855F7), Color(0xFFEC4899))

    fun reset(n: Int) {
        discCount = n
        pegs = listOf((n downTo 1).toList(), emptyList(), emptyList())
        selectedPeg = null
        moves = 0
        won = false
    }

    LaunchedEffect(Unit) { reset(4) }

    fun tapPeg(pegIdx: Int) {
        if (won) return
        val sel = selectedPeg
        if (sel == null) {
            if (pegs[pegIdx].isNotEmpty()) {
                selectedPeg = pegIdx
                feedback.tap()
            }
            return
        }
        if (sel == pegIdx) {
            selectedPeg = null
            return
        }
        val fromList = pegs[sel]
        val toList = pegs[pegIdx]
        val disc = fromList.lastOrNull() ?: return
        if (toList.isEmpty() || toList.last() > disc) {
            val next = pegs.map { it.toMutableList() }
            next[sel].removeAt(next[sel].lastIndex)
            next[pegIdx].add(disc)
            pegs = next
            selectedPeg = null
            moves++
            feedback.action()
            if (next[2].size == discCount) {
                won = true
                feedback.win()
                val minMoves = (2.0.pow(discCount).toInt() - 1)
                val bonus = (500 - (moves - minMoves) * 10).coerceAtLeast(100)
                onScoreUpdate(bonus)
            }
        } else {
            selectedPeg = null
            feedback.lose()
        }
    }

    val minTarget = (2.0.pow(discCount).toInt() - 1)

    ZunvoraGameScaffold(
        title = if (isArabic) "برج هانوي" else "Tower of Hanoi",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { reset(discCount) }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3, 4, 5, 6).forEach { n ->
                FilterChip(
                    selected = discCount == n,
                    onClick = {
                        feedback.tap()
                        reset(n)
                    },
                    label = { Text(if (isArabic) "$n أقراص" else "$n Discs") }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "الحركات" else "Moves",
                value = "$moves",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "المثالي" else "Par",
                value = "$minTarget",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (won) {
            GameResultBanner(
                headline = if (isArabic) "إنجاز رائع!" else "Tower Complete!",
                detail = if (isArabic) "نقلت جميع الأقراص في $moves حركة" else "Solved in $moves moves (Par $minTarget)",
                buttonLabel = if (isArabic) "العب مجددًا" else "Play Again",
                onAction = { reset(discCount) }
            )
        }

        Text(
            text = if (isArabic) "انقر على عمود المصدر ثم عمود الوجهة لنقل القرص العلوي"
            else "Tap source peg then destination peg to move the top disc",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            pegs.forEachIndexed { pegIndex, stack ->
                val isSelected = selectedPeg == pegIndex
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { tapPeg(pegIndex) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) ZunGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .fillMaxSize(0.85f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            stack.asReversed().forEach { disc ->
                                val frac = 0.32f + (disc.toFloat() / discCount) * 0.65f
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(discColors[(disc - 1) % discColors.size])
                                        .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$disc",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (pegIndex == 2) ZunEmerald else MaterialTheme.colorScheme.outline)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 4. Mastermind / Code Breaker (4-peg secret sequence, 10 attempts)
@Composable
fun MastermindGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val palette = listOf(ZunCoral, ZunGold, ZunEmerald, ZunCyanBright, Color(0xFFA855F7), Color(0xFFEC4899))
    var secret by remember { mutableStateOf(List(4) { Random.nextInt(palette.size) }) }
    var currentGuess by remember { mutableStateOf(List(4) { 0 }) }
    var activeSlot by remember { mutableIntStateOf(0) }
    var history by remember { mutableStateOf(listOf<Triple<List<Int>, Int, Int>>()) }
    var status by remember { mutableIntStateOf(0) } // 0=playing, 1=won, 2=lost

    fun newGame() {
        secret = List(4) { Random.nextInt(palette.size) }
        currentGuess = List(4) { 0 }
        activeSlot = 0
        history = emptyList()
        status = 0
    }

    fun evaluate(guess: List<Int>): Pair<Int, Int> {
        var exact = 0
        val remSecret = mutableListOf<Int>()
        val remGuess = mutableListOf<Int>()
        for (i in 0 until 4) {
            if (guess[i] == secret[i]) exact++ else {
                remSecret.add(secret[i])
                remGuess.add(guess[i])
            }
        }
        var colorOnly = 0
        for (g in remGuess) {
            val idx = remSecret.indexOf(g)
            if (idx >= 0) {
                colorOnly++
                remSecret.removeAt(idx)
            }
        }
        return exact to colorOnly
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "كاسر الشفرة" else "Code Breaker",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { newGame() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "المحاولات" else "Tries",
                value = "${history.size}/10",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (status != 0) {
            GameResultBanner(
                headline = if (status == 1) {
                    if (isArabic) "فككت الشفرة السرية!" else "Code Cracked!"
                } else {
                    if (isArabic) "نفدت المحاولات" else "Out of Attempts"
                },
                detail = if (isArabic) "اللون الأخضر = مكان صحيح، الأصفر = لون صحيح"
                else "Green = exact position, Gold = right color wrong spot",
                buttonLabel = if (isArabic) "تحدٍ جديد" else "New Code",
                onAction = { newGame() }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            history.forEachIndexed { idx, (guess, exact, colorOnly) ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("#${idx + 1}", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            guess.forEach { cIdx ->
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(palette[cIdx])
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ZunEmerald.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    "✓$exact",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = ZunEmerald,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ZunGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    "●$colorOnly",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = ZunGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    currentGuess.forEachIndexed { idx, cIdx ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(palette[cIdx])
                                .border(
                                    width = if (activeSlot == idx) 3.dp else 1.5.dp,
                                    color = if (activeSlot == idx) Color.White else Color.Black.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable(enabled = status == 0) { activeSlot = idx }
                        )
                    }
                    Button(
                        enabled = status == 0,
                        onClick = {
                            val (exact, colorOnly) = evaluate(currentGuess)
                            val nextHist = history + Triple(currentGuess, exact, colorOnly)
                            history = nextHist
                            if (exact == 4) {
                                status = 1
                                feedback.win()
                                onScoreUpdate((11 - nextHist.size) * 100)
                            } else if (nextHist.size >= 10) {
                                status = 2
                                feedback.lose()
                            } else {
                                feedback.action()
                            }
                        }
                    ) {
                        Text(if (isArabic) "تحقق" else "Check")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    palette.forEachIndexed { colorIdx, color ->
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                .clickable(enabled = status == 0) {
                                    feedback.tap()
                                    val copy = currentGuess.toMutableList()
                                    copy[activeSlot] = colorIdx
                                    currentGuess = copy
                                    activeSlot = (activeSlot + 1) % 4
                                }
                        )
                    }
                }
            }
        }
    }
}

// 5. Verbus Word Guess (omnitekton/verbus inspired bilingual rapid-fire word puzzle)
private data class VerbusWordEntry(
    val wordEn: String,
    val wordAr: String,
    val hintEn: String,
    val hintAr: String,
    val topicEn: String,
    val topicAr: String
)

private val VERBUS_WORDS = listOf(
    VerbusWordEntry("ELEPHANT", "فيل", "Largest land mammal with a trunk", "أضخم حيوان بري بخرطوم طويل", "Animals", "حيوانات"),
    VerbusWordEntry("GALAXY", "مجرة", "Vast system of billions of stars", "تجمع هائل لمليارات النجوم", "Space", "فضاء"),
    VerbusWordEntry("PYRAMID", "هرم", "Ancient monument of Egypt", "أثر فرعوني مثلث الأضلاع", "History", "تاريخ"),
    VerbusWordEntry("FOOTBALL", "كرة القدم", "World's most popular 11v11 sport", "الرياضة الأشهر عالميًا بـ 11 لاعبًا", "Sports", "رياضة"),
    VerbusWordEntry("COMPASS", "بوصلة", "Instrument that points North", "أداة تحدد الاتجاه نحو الشمال", "Science", "علوم"),
    VerbusWordEntry("VOLCANO", "بركان", "Mountain that erupts magma", "جبل يقذف الحمم الصهارية", "Nature", "طبيعة"),
    VerbusWordEntry("KEYBOARD", "لوحة مفاتيح", "Input device for typing text", "أداة إدخال الحروف في الحاسوب", "Tech", "تقنية"),
    VerbusWordEntry("CHESS", "شطرنج", "64-square strategy king game", "لعبة ملوك استراتيجية من 64 خانة", "Games", "ألعاب"),
    VerbusWordEntry("DOLPHIN", "دولفين", "Intelligent oceanic mammal", "ثديي بحري ذكي وصديق للإنسان", "Animals", "حيوانات"),
    VerbusWordEntry("DIAMOND", "ألماس", "Hardest natural gemstone", "أصلب حجر كريم طبيعي", "Science", "علوم"),
    VerbusWordEntry("DESERT", "صحراء", "Dry sandy expanse with dunes", "أرض جافة بكثبان رملية", "Nature", "طبيعة"),
    VerbusWordEntry("TIGER", "نمر", "Striped big cat predator", "سنوري مفترس مخطط الفراء", "Animals", "حيوانات"),
    VerbusWordEntry("ORBIT", "مدار", "Curved path of a planet around a star", "المسار الدائري للكوكب حول النجم", "Space", "فضاء"),
    VerbusWordEntry("BRIDGE", "جسر", "Structure spanning across water", "بناء يربط ضفتين فوق النهر", "Places", "أماكن"),
    VerbusWordEntry("CAMEL", "جمل", "Ship of the desert", "يلقب بسفينة الصحراء", "Animals", "حيوانات"),
    VerbusWordEntry("METEOR", "نيزك", "Streak of light entering the atmosphere", "جسم سماوي يشتعل في الغلاف الجوي", "Space", "فضاء"),
    VerbusWordEntry("ISLAND", "جزيرة", "Land completely surrounded by water", "أرض تحيط بها المياه من كل جانب", "Nature", "طبيعة"),
    VerbusWordEntry("TROPHY", "كأس", "Championship victory prize", "جائزة الفوز بالبطولة", "Sports", "رياضة")
)

@Composable
fun VerbusWordGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var queue by remember { mutableStateOf(VERBUS_WORDS.shuffled()) }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var input by remember { mutableStateOf("") }
    var revealedCount by remember { mutableIntStateOf(1) }
    var feedbackMsg by remember { mutableStateOf<String?>(null) }

    fun reset() {
        queue = VERBUS_WORDS.shuffled()
        idx = 0
        score = 0
        timeLeft = 60
        input = ""
        revealedCount = 1
        feedbackMsg = null
    }

    LaunchedEffect(timeLeft) {
        if (timeLeft > 0) {
            delay(1000)
            timeLeft--
            if (timeLeft == 0) {
                feedback.win()
                onScoreUpdate(score)
            }
        }
    }

    val current = queue[idx % queue.size]
    val answer = if (isArabic) current.wordAr else current.wordEn

    fun maskedWord(): String {
        return answer.mapIndexed { i, ch ->
            when {
                ch == ' ' -> "  "
                i < revealedCount -> "$ch "
                else -> "_ "
            }
        }.joinToString("").trim()
    }

    fun submitGuess() {
        val normInput = input.trim().uppercase()
        val normAns = answer.trim().uppercase()
        if (normInput == normAns) {
            score += (120 - (revealedCount - 1) * 20).coerceAtLeast(40)
            feedback.score()
            feedbackMsg = if (isArabic) "إجابة صحيحة! +نقاط" else "Correct! +Points"
            idx++
            input = ""
            revealedCount = 1
        } else {
            feedback.lose()
            feedbackMsg = if (isArabic) "حاول مرة أخرى أو اكشف حرفًا" else "Try again or reveal a letter"
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "تخمين الكلمات (Verbus)" else "Verbus Word Guess",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { reset() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "النقاط" else "Score",
                value = "$score",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الوقت" else "Time",
                value = "${timeLeft}s",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (timeLeft == 0) {
            GameResultBanner(
                headline = if (isArabic) "انتهى التحدي!" else "Time's Up!",
                detail = if (isArabic) "مجموعك النهائي: $score" else "Final Score: $score",
                buttonLabel = if (isArabic) "جولة جديدة" else "Play Again",
                onAction = { reset() }
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = ZunCyanBright.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (isArabic) current.topicAr else current.topicEn,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = ZunCyanBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isArabic) current.hintAr else current.hintEn,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = maskedWord(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = ZunGold,
                        letterSpacing = 2.sp
                    )
                    feedbackMsg?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = ZunEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                label = { Text(if (isArabic) "اكتب الكلمة هنا" else "Type the word") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        feedback.tap()
                        if (revealedCount < answer.length) revealedCount++
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isArabic) "كشف حرف" else "Hint")
                }
                OutlinedButton(
                    onClick = {
                        feedback.tap()
                        idx++
                        input = ""
                        revealedCount = 1
                        feedbackMsg = null
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isArabic) "تخطي" else "Skip")
                }
                Button(
                    onClick = { submitGuess() },
                    modifier = Modifier.weight(1.3f),
                    colors = ButtonDefaults.buttonColors(containerColor = ZunEmerald)
                ) {
                    Text(if (isArabic) "تأكيد" else "Submit")
                }
            }
        }
    }
}
