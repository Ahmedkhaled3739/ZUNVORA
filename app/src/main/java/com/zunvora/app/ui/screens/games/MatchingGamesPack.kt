package com.zunvora.app.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zunvora.app.ui.LocalZunvoraFeedback
import com.zunvora.app.ui.theme.ZunCoral
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunEmerald
import com.zunvora.app.ui.theme.ZunGold
import com.zunvora.app.ui.theme.ZunViolet
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

@Serializable
private data class BlockBlastSavedState(
    val grid: List<Int>,
    val score: Int,
    val trayIds: List<Int>
)

// 10. Block Blast (8x8 Polyomino Tray + Line Clear Combos + Auto-Save)
@Composable
fun BlockBlastGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    savedStateJson: String?,
    onSaveState: (String, String) -> Unit,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val shapes = remember {
        listOf(
            listOf(0 to 0),
            listOf(0 to 0, 0 to 1),
            listOf(0 to 0, 1 to 0),
            listOf(0 to 0, 0 to 1, 0 to 2),
            listOf(0 to 0, 1 to 0, 2 to 0),
            listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1),
            listOf(0 to 0, 1 to 0, 2 to 0, 2 to 1),
            listOf(0 to 0, 0 to 1, 0 to 2, 1 to 1),
            listOf(0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1, 1 to 2, 2 to 0, 2 to 1, 2 to 2).take(5) // L/big
        )
    }
    val palette = listOf(Color(0xFF1E293B), ZunCyanBright, ZunGold, ZunCoral, ZunEmerald, ZunViolet, Color(0xFFF97316))

    fun randomTray(): List<Int> = List(3) { Random.nextInt(shapes.size) }

    val restored = remember(savedStateJson) {
        savedStateJson?.takeIf { it.isNotBlank() }?.let {
            runCatching { Json.decodeFromString<BlockBlastSavedState>(it) }.getOrNull()
        }
    }

    var grid by remember { mutableStateOf(restored?.grid?.takeIf { it.size == 64 } ?: List(64) { 0 }) }
    var tray by remember { mutableStateOf(restored?.trayIds?.takeIf { it.isNotEmpty() } ?: randomTray()) }
    var selectedSlot by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(restored?.score ?: 0) }
    var gameOver by remember { mutableStateOf(false) }

    fun canPlace(g: List<Int>, shapeIdx: Int, r0: Int, c0: Int): Boolean {
        return shapes[shapeIdx].all { (dr, dc) ->
            val r = r0 + dr; val c = c0 + dc
            r in 0..7 && c in 0..7 && g[r * 8 + c] == 0
        }
    }

    fun anyMoveLeft(g: List<Int>, t: List<Int>): Boolean =
        t.any { sIdx -> (0 until 64).any { canPlace(g, sIdx, it / 8, it % 8) } }

    fun persist(g: List<Int>, sc: Int, tr: List<Int>) {
        val label = if (isArabic) "نقاط $sc" else "Score $sc"
        runCatching { onSaveState(Json.encodeToString(BlockBlastSavedState(g, sc, tr)), label) }
    }

    fun reset() {
        grid = List(64) { 0 }
        tray = randomTray()
        selectedSlot = 0
        score = 0
        gameOver = false
        persist(grid, 0, tray)
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "بلوك بلاست" else "Block Blast",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "النقاط" else "SCORE", "$score", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, score)}", Modifier.weight(1f))
        }

        if (gameOver) {
            GameResultBanner(
                headline = if (isArabic) "لا توجد مساحة متبقية" else "Board Full!",
                detail = "${if (isArabic) "نتيجتك" else "Final Score"}: $score",
                buttonLabel = if (isArabic) "العب مجددًا" else "Try Again",
                onAction = ::reset
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (r in 0..7) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (c in 0..7) {
                            val idx = r * 8 + c
                            val colorIdx = grid[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(palette[colorIdx % palette.size], RoundedCornerShape(6.dp))
                                    .clickable(enabled = !gameOver && selectedSlot in tray.indices) {
                                        val shapeIdx = tray[selectedSlot]
                                        if (canPlace(grid, shapeIdx, r, c)) {
                                            val next = grid.toMutableList()
                                            val cPick = (shapeIdx % 6) + 1
                                            shapes[shapeIdx].forEach { (dr, dc) -> next[(r + dr) * 8 + (c + dc)] = cPick }
                                            val fullRows = (0..7).filter { rr -> (0..7).all { cc -> next[rr * 8 + cc] != 0 } }
                                            val fullCols = (0..7).filter { cc -> (0..7).all { rr -> next[rr * 8 + cc] != 0 } }
                                            fullRows.forEach { rr -> (0..7).forEach { cc -> next[rr * 8 + cc] = 0 } }
                                            fullCols.forEach { cc -> (0..7).forEach { rr -> next[rr * 8 + cc] = 0 } }
                                            val lines = fullRows.size + fullCols.size
                                            val gained = shapes[shapeIdx].size * 5 + lines * lines * 40
                                            score += gained
                                            if (lines > 0) feedback.score() else feedback.tap()

                                            val nextTray = tray.toMutableList().apply { removeAt(selectedSlot) }
                                            val finalTray = if (nextTray.isEmpty()) randomTray() else nextTray
                                            grid = next
                                            tray = finalTray
                                            selectedSlot = 0
                                            if (!anyMoveLeft(next, finalTray)) {
                                                gameOver = true
                                                feedback.lose()
                                            }
                                            onScoreUpdate(score)
                                            persist(next, score, finalTray)
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            tray.forEachIndexed { idx, sIdx ->
                val isSel = selectedSlot == idx
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(78.dp)
                        .clickable {
                            feedback.tap()
                            selectedSlot = idx
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(2.dp, if (isSel) ZunGold else Color.Transparent)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            for (rr in 0..2) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    for (cc in 0..2) {
                                        val filled = (rr to cc) in shapes[sIdx]
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .background(
                                                    if (filled) palette[(sIdx % 6) + 1] else Color.Transparent,
                                                    RoundedCornerShape(3.dp)
                                                )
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

// 11. Fruit Merge (Suika Drop & Merge Physics)
@Composable
fun FruitMergeGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    data class Fruit(val id: Int, var x: Float, var y: Float, var vx: Float, var vy: Float, val tier: Int)

    val radii = listOf(0.045f, 0.06f, 0.075f, 0.09f, 0.11f, 0.13f, 0.15f, 0.175f)
    val fruitColors = listOf(
        Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFA855F7), Color(0xFFFACC15),
        Color(0xFF22C55E), Color(0xFFEC4899), Color(0xFF38BDF8), Color(0xFF15803D)
    )

    var fruits by remember { mutableStateOf(listOf<Fruit>()) }
    var nextTier by remember { mutableIntStateOf(Random.nextInt(3)) }
    var dropX by remember { mutableFloatStateOf(0.5f) }
    var score by remember { mutableIntStateOf(0) }
    var idSeq by remember { mutableIntStateOf(1) }
    var gameOver by remember { mutableStateOf(false) }

    LaunchedEffect(gameOver) {
        while (!gameOver) {
            delay(16L)
            val list = fruits.map { it.copy() }.toMutableList()
            for (f in list) {
                f.vy += 0.0012f
                f.x += f.vx
                f.y += f.vy
                f.vx *= 0.985f
                val r = radii[f.tier]
                if (f.x < r) { f.x = r; f.vx = -f.vx * 0.4f }
                if (f.x > 1f - r) { f.x = 1f - r; f.vx = -f.vx * 0.4f }
                if (f.y > 0.96f - r) { f.y = 0.96f - r; f.vy = -f.vy * 0.25f }
            }
            val toRemove = mutableSetOf<Int>()
            val mergedAdds = mutableListOf<Fruit>()
            for (i in 0 until list.size) {
                if (list[i].id in toRemove) continue
                for (j in i + 1 until list.size) {
                    if (list[j].id in toRemove) continue
                    val a = list[i]; val b = list[j]
                    val minDist = radii[a.tier] + radii[b.tier]
                    val dx = b.x - a.x; val dy = b.y - a.y
                    val d = hypot(dx, dy)
                    if (d < minDist) {
                        if (a.tier == b.tier && a.tier < radii.lastIndex) {
                            toRemove.add(a.id); toRemove.add(b.id)
                            val newTier = a.tier + 1
                            mergedAdds.add(Fruit(idSeq++, (a.x + b.x) / 2f, (a.y + b.y) / 2f, 0f, -0.004f, newTier))
                            score += (newTier + 1) * 15
                            feedback.score()
                            onScoreUpdate(score)
                            break
                        } else if (d > 0.0001f) {
                            val overlap = (minDist - d) * 0.5f
                            val nx = dx / d; val ny = dy / d
                            a.x -= nx * overlap; a.y -= ny * overlap
                            b.x += nx * overlap; b.y += ny * overlap
                        }
                    }
                }
            }
            val updated = list.filter { it.id !in toRemove } + mergedAdds
            fruits = updated
            if (updated.count { it.y < 0.14f && kotlin.math.abs(it.vy) < 0.002f } > 0 && updated.size > 6) {
                gameOver = true
                feedback.lose()
            }
        }
    }

    fun reset() {
        fruits = emptyList()
        score = 0
        nextTier = Random.nextInt(3)
        gameOver = false
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "دمج الفواكه" else "Fruit Merge",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "النقاط" else "SCORE", "$score", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, score)}", Modifier.weight(1f))
        }
        if (gameOver) {
            GameResultBanner(
                headline = if (isArabic) "امتلأ الوعاء!" else "Bucket Full!",
                detail = "${if (isArabic) "النتيجة" else "Score"}: $score",
                buttonLabel = if (isArabic) "إعادة" else "Play Again",
                onAction = ::reset
            )
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(gameOver) {
                    detectTapGestures { offset ->
                        if (!gameOver) {
                            val nx = (offset.x / size.width).coerceIn(0.1f, 0.9f)
                            dropX = nx
                            fruits = fruits + Fruit(idSeq++, nx, 0.12f, 0f, 0.002f, nextTier)
                            nextTier = Random.nextInt(4)
                            feedback.tap()
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Danger line
                drawLine(
                    color = ZunCoral.copy(alpha = 0.5f),
                    start = Offset(0f, size.height * 0.16f),
                    end = Offset(size.width, size.height * 0.16f),
                    strokeWidth = 3f
                )
                // Preview next fruit at top
                drawCircle(
                    color = fruitColors[nextTier],
                    radius = radii[nextTier] * size.width,
                    center = Offset(dropX * size.width, size.height * 0.08f)
                )
                for (f in fruits) {
                    drawCircle(
                        color = fruitColors[f.tier],
                        radius = radii[f.tier] * size.width,
                        center = Offset(f.x * size.width, f.y * size.height)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f),
                        radius = radii[f.tier] * size.width * 0.35f,
                        center = Offset(f.x * size.width - radii[f.tier] * size.width * 0.28f, f.y * size.height - radii[f.tier] * size.width * 0.28f)
                    )
                }
            }
        }
    }
}

// 12. SameGame (Cluster Clear with Gravity Collapse — MIT sgtpuzzles)
@Composable
fun SameGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val rows = 10; val cols = 8
    val colors = listOf(Color.Transparent, ZunCoral, ZunCyanBright, ZunGold, ZunEmerald, ZunViolet)

    fun newBoard(): IntArray = IntArray(rows * cols) { Random.nextInt(1, 5) }

    var board by remember { mutableStateOf(newBoard()) }
    var score by remember { mutableIntStateOf(0) }

    fun clusterAt(b: IntArray, idx: Int): List<Int> {
        val color = b[idx]
        if (color == 0) return emptyList()
        val visited = mutableSetOf<Int>()
        val queue = ArrayDeque<Int>()
        queue.add(idx); visited.add(idx)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            val r = cur / cols; val c = cur % cols
            for ((nr, nc) in listOf((r - 1) to c, (r + 1) to c, r to (c - 1), r to (c + 1))) {
                if (nr in 0 until rows && nc in 0 until cols) {
                    val ni = nr * cols + nc
                    if (ni !in visited && b[ni] == color) {
                        visited.add(ni); queue.add(ni)
                    }
                }
            }
        }
        return visited.toList()
    }

    fun collapse(b: IntArray): IntArray {
        val next = IntArray(rows * cols)
        var targetCol = 0
        for (c in 0 until cols) {
            val colVals = mutableListOf<Int>()
            for (r in rows - 1 downTo 0) {
                if (b[r * cols + c] != 0) colVals.add(b[r * cols + c])
            }
            if (colVals.isNotEmpty()) {
                for (i in colVals.indices) {
                    next[(rows - 1 - i) * cols + targetCol] = colVals[i]
                }
                targetCol++
            }
        }
        return next
    }

    val anyCluster = remember(board) { board.indices.any { clusterAt(board, it).size >= 2 } }
    val clearedAll = board.all { it == 0 }

    fun reset() { board = newBoard(); score = 0 }

    ZunvoraGameScaffold(
        title = if (isArabic) "تطابق المجموعات" else "SameGame",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "النقاط" else "SCORE", "$score", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, score)}", Modifier.weight(1f))
        }
        if (!anyCluster) {
            GameResultBanner(
                headline = if (clearedAll) (if (isArabic) "تصفية كاملة!" else "Board Cleared!") else (if (isArabic) "لا توجد مجموعات" else "No Pairs Left"),
                detail = "${if (isArabic) "النقاط" else "Score"}: $score",
                buttonLabel = if (isArabic) "جولة جديدة" else "New Board",
                onAction = ::reset
            )
        }
        Column(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        val col = board[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors[col])
                                .clickable(enabled = col != 0) {
                                    val cluster = clusterAt(board, idx)
                                    if (cluster.size >= 2) {
                                        val next = board.copyOf()
                                        cluster.forEach { next[it] = 0 }
                                        board = collapse(next)
                                        val pts = (cluster.size - 1) * (cluster.size - 1) * 10
                                        score += pts
                                        feedback.score()
                                        onScoreUpdate(score)
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}

// 13. Gem Swap Match-3 (8x8 Cascade Engine)
@Composable
fun GemMatch3GameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val n = 8
    val gemColors = listOf(Color.Transparent, ZunCoral, ZunCyanBright, ZunGold, ZunEmerald, ZunViolet, Color(0xFFF97316))
    val gemIcons = listOf("", "◆", "●", "★", "▲", "⬢", "✦")

    fun findMatches(b: IntArray): Set<Int> {
        val m = mutableSetOf<Int>()
        for (r in 0 until n) for (c in 0 until n - 2) {
            val v = b[r * n + c]
            if (v != 0 && b[r * n + c + 1] == v && b[r * n + c + 2] == v) {
                m.add(r * n + c); m.add(r * n + c + 1); m.add(r * n + c + 2)
            }
        }
        for (c in 0 until n) for (r in 0 until n - 2) {
            val v = b[r * n + c]
            if (v != 0 && b[(r + 1) * n + c] == v && b[(r + 2) * n + c] == v) {
                m.add(r * n + c); m.add((r + 1) * n + c); m.add((r + 2) * n + c)
            }
        }
        return m
    }

    fun resolveCascades(init: IntArray): Pair<IntArray, Int> {
        val b = init.copyOf()
        var pts = 0
        while (true) {
            val matches = findMatches(b)
            if (matches.isEmpty()) break
            pts += matches.size * 20
            matches.forEach { b[it] = 0 }
            for (c in 0 until n) {
                var writeR = n - 1
                for (r in n - 1 downTo 0) {
                    if (b[r * n + c] != 0) {
                        b[writeR * n + c] = b[r * n + c]
                        if (writeR != r) b[r * n + c] = 0
                        writeR--
                    }
                }
                for (r in writeR downTo 0) b[r * n + c] = Random.nextInt(1, gemColors.size)
            }
        }
        return b to pts
    }

    fun cleanStart(): IntArray {
        val raw = IntArray(n * n) { Random.nextInt(1, gemColors.size) }
        return resolveCascades(raw).first
    }

    var board by remember { mutableStateOf(cleanStart()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var movesLeft by remember { mutableIntStateOf(25) }
    var score by remember { mutableIntStateOf(0) }

    fun reset() {
        board = cleanStart()
        selected = null
        movesLeft = 25
        score = 0
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "مطابقة الجواهر" else "Gem Swap Match-3",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "النقاط" else "SCORE", "$score", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الحركات" else "MOVES", "$movesLeft", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, score)}", Modifier.weight(1f))
        }
        if (movesLeft <= 0) {
            GameResultBanner(
                headline = if (isArabic) "انتهت الحركات!" else "Out of Moves!",
                detail = "${if (isArabic) "النتيجة" else "Final Score"}: $score",
                buttonLabel = if (isArabic) "العب مجددًا" else "Play Again",
                onAction = ::reset
            )
        }
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 0 until n) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in 0 until n) {
                            val idx = r * n + c
                            val g = board[idx]
                            val isSel = selected == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) Color.White.copy(alpha = 0.2f) else gemColors[g].copy(alpha = 0.22f))
                                    .border(if (isSel) 2.dp else 1.dp, if (isSel) ZunGold else gemColors[g].copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .clickable(enabled = movesLeft > 0) {
                                        val s = selected
                                        if (s == null) {
                                            feedback.tap()
                                            selected = idx
                                        } else if (s == idx) {
                                            selected = null
                                        } else {
                                            val sr = s / n; val sc = s % n
                                            val adj = kotlin.math.abs(sr - r) + kotlin.math.abs(sc - c) == 1
                                            if (adj) {
                                                val swapped = board.copyOf()
                                                val tmp = swapped[s]; swapped[s] = swapped[idx]; swapped[idx] = tmp
                                                if (findMatches(swapped).isNotEmpty()) {
                                                    val (resolved, pts) = resolveCascades(swapped)
                                                    board = resolved
                                                    score += pts
                                                    movesLeft--
                                                    feedback.score()
                                                    onScoreUpdate(score)
                                                    if (movesLeft == 0) feedback.win()
                                                } else {
                                                    feedback.tap()
                                                }
                                                selected = null
                                            } else {
                                                selected = idx
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(gemIcons[g], fontSize = 20.sp, color = gemColors[g])
                            }
                        }
                    }
                }
            }
        }
    }
}

// 14. Bubble Shooter (Cannon Aim + Wall Bounce + Cluster Pop)
@Composable
fun BubbleShooterGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val rows = 10; val cols = 8
    val colors = listOf(Color.Transparent, ZunCoral, ZunCyanBright, ZunGold, ZunEmerald, ZunViolet)

    fun initBubbles(): IntArray = IntArray(rows * cols) { i ->
        if (i / cols < 4) Random.nextInt(1, colors.size) else 0
    }

    var grid by remember { mutableStateOf(initBubbles()) }
    var shooterColor by remember { mutableIntStateOf(Random.nextInt(1, colors.size)) }
    var bulletX by remember { mutableFloatStateOf(-1f) }
    var bulletY by remember { mutableFloatStateOf(-1f) }
    var bvx by remember { mutableFloatStateOf(0f) }
    var bvy by remember { mutableFloatStateOf(0f) }
    var score by remember { mutableIntStateOf(0) }

    fun popCluster(g: IntArray, startIdx: Int, cColor: Int): Int {
        val visited = mutableSetOf<Int>()
        val q = ArrayDeque<Int>()
        q.add(startIdx); visited.add(startIdx)
        while (q.isNotEmpty()) {
            val cur = q.removeFirst()
            val r = cur / cols; val c = cur % cols
            for ((nr, nc) in listOf((r - 1) to c, (r + 1) to c, r to (c - 1), r to (c + 1))) {
                if (nr in 0 until rows && nc in 0 until cols) {
                    val ni = nr * cols + nc
                    if (ni !in visited && g[ni] == cColor) {
                        visited.add(ni); q.add(ni)
                    }
                }
            }
        }
        if (visited.size >= 3) {
            visited.forEach { g[it] = 0 }
            return visited.size * 30
        }
        return 0
    }

    LaunchedEffect(bulletX >= 0f) {
        while (bulletX >= 0f) {
            delay(16L)
            bulletX += bvx
            bulletY += bvy
            if (bulletX < 0.06f) { bulletX = 0.06f; bvx = -bvx }
            if (bulletX > 0.94f) { bulletX = 0.94f; bvx = -bvx }

            val curR = (bulletY * rows).toInt().coerceIn(0, rows - 1)
            val curC = (bulletX * cols).toInt().coerceIn(0, cols - 1)
            val hitCeiling = bulletY <= 0.04f
            val hitBubble = grid[curR * cols + curC] != 0
            if (hitCeiling || hitBubble) {
                val placeR = if (hitCeiling) 0 else (curR + 1).coerceAtMost(rows - 1)
                val placeIdx = placeR * cols + curC
                val next = grid.copyOf()
                next[placeIdx] = shooterColor
                val pts = popCluster(next, placeIdx, shooterColor)
                if (pts > 0) {
                    score += pts
                    feedback.score()
                    onScoreUpdate(score)
                } else {
                    feedback.tap()
                }
                if (next.all { it == 0 }) {
                    score += 250
                    grid = initBubbles()
                    feedback.win()
                } else {
                    grid = next
                }
                bulletX = -1f
                shooterColor = Random.nextInt(1, colors.size)
            }
        }
    }

    fun reset() {
        grid = initBubbles()
        bulletX = -1f
        score = 0
        shooterColor = Random.nextInt(1, colors.size)
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "مطلق الفقاعات" else "Bubble Shooter",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "النقاط" else "SCORE", "$score", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "${maxOf(bestScore, score)}", Modifier.weight(1f))
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF082F49),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        if (bulletX < 0f) {
                            val nx = pos.x / size.width
                            val ny = pos.y / size.height
                            val ang = atan2((ny - 0.92f).toDouble(), (nx - 0.5f).toDouble())
                            val clampedAng = ang.coerceIn(-PI + 0.25, -0.25)
                            bulletX = 0.5f; bulletY = 0.90f
                            bvx = (cos(clampedAng) * 0.025).toFloat()
                            bvy = (sin(clampedAng) * 0.025).toFloat()
                            feedback.tap()
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellW = size.width / cols
                val cellH = size.height / rows
                val rad = minOf(cellW, cellH) * 0.44f
                for (r in 0 until rows) for (c in 0 until cols) {
                    val v = grid[r * cols + c]
                    if (v != 0) {
                        drawCircle(colors[v], rad, Offset((c + 0.5f) * cellW, (r + 0.5f) * cellH))
                    }
                }
                if (bulletX >= 0f) {
                    drawCircle(colors[shooterColor], rad, Offset(bulletX * size.width, bulletY * size.height))
                } else {
                    drawCircle(colors[shooterColor], rad * 1.1f, Offset(size.width * 0.5f, size.height * 0.92f))
                }
            }
        }
    }
}

// 15. Open Flood (GunshipPenguin/open_flood MIT — 12x12 Color Strategy)
@Composable
fun ColorFloodGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val n = 12
    val maxSteps = 22
    val palette = listOf(ZunCoral, ZunCyanBright, ZunGold, ZunEmerald, ZunViolet, Color(0xFFF97316))

    var board by remember { mutableStateOf(IntArray(n * n) { Random.nextInt(palette.size) }) }
    var steps by remember { mutableIntStateOf(0) }

    fun flood(b: IntArray, newColor: Int): IntArray {
        val oldColor = b[0]
        if (oldColor == newColor) return b
        val next = b.copyOf()
        val visited = mutableSetOf(0)
        val q = ArrayDeque<Int>().apply { add(0) }
        while (q.isNotEmpty()) {
            val cur = q.removeFirst()
            next[cur] = newColor
            val r = cur / n; val c = cur % n
            for ((nr, nc) in listOf((r - 1) to c, (r + 1) to c, r to (c - 1), r to (c + 1))) {
                if (nr in 0 until n && nc in 0 until n) {
                    val ni = nr * n + nc
                    if (ni !in visited && b[ni] == oldColor) {
                        visited.add(ni); q.add(ni)
                    }
                }
            }
        }
        return next
    }

    val won = board.all { it == board[0] }
    val lost = !won && steps >= maxSteps

    fun reset() { board = IntArray(n * n) { Random.nextInt(palette.size) }; steps = 0 }

    ZunvoraGameScaffold(
        title = if (isArabic) "فيضان الألوان" else "Open Flood",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = ::reset
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(if (isArabic) "الخطوات" else "STEPS", "$steps/$maxSteps", Modifier.weight(1f))
            HudStatPill(if (isArabic) "الأفضل" else "BEST", "$bestScore", Modifier.weight(1f))
        }
        if (won || lost) {
            val pts = if (won) (maxSteps - steps + 5) * 40 else 0
            GameResultBanner(
                headline = if (won) (if (isArabic) "وحدت اللوحة!" else "Flood Complete!") else (if (isArabic) "نفدت الخطوات" else "Out of Steps"),
                detail = if (won) "${if (isArabic) "النقاط" else "Score"}: $pts" else "",
                buttonLabel = if (isArabic) "جولة جديدة" else "New Board",
                onAction = ::reset
            )
        }
        Column(modifier = Modifier.fillMaxWidth().aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (c in 0 until n) {
                        Box(modifier = Modifier.weight(1f).fillMaxSize().background(palette[board[r * n + c]], RoundedCornerShape(3.dp)))
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            palette.forEachIndexed { idx, col ->
                val isCurrent = board[0] == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(col)
                        .border(if (isCurrent) 3.dp else 0.dp, Color.White, CircleShape)
                        .clickable(enabled = !won && !lost && !isCurrent) {
                            feedback.tap()
                            val next = flood(board, idx)
                            board = next
                            steps++
                            if (next.all { it == idx }) {
                                val pts = (maxSteps - steps + 5) * 40
                                feedback.win()
                                onScoreUpdate(pts)
                            } else if (steps >= maxSteps) {
                                feedback.lose()
                            }
                        }
                )
            }
        }
    }
}
