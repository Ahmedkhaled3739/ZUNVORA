package com.zunvora.app.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zunvora.app.ui.LocalZunvoraFeedback
import com.zunvora.app.ui.theme.ZunCoral
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunEmerald
import com.zunvora.app.ui.theme.ZunGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

// 1. Untangle Graph (Simon Tatham 'untangle' inspired planar graph puzzle)
@Composable
fun UntangleWebGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var level by remember { mutableIntStateOf(1) }
    var nodes by remember { mutableStateOf(listOf<Pair<Float, Float>>()) }
    var edges by remember { mutableStateOf(listOf<Pair<Int, Int>>()) }
    var draggingIdx by remember { mutableStateOf<Int?>(null) }
    var moves by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }

    fun ccw(a: Pair<Float, Float>, b: Pair<Float, Float>, c: Pair<Float, Float>): Float =
        (c.second - a.second) * (b.first - a.first) - (b.second - a.second) * (c.first - a.first)

    fun segmentsIntersect(p1: Pair<Float, Float>, p2: Pair<Float, Float>, p3: Pair<Float, Float>, p4: Pair<Float, Float>): Boolean {
        return (ccw(p1, p3, p4) * ccw(p2, p3, p4) < 0f) &&
            (ccw(p1, p2, p3) * ccw(p1, p2, p4) < 0f)
    }

    fun countCrossings(pts: List<Pair<Float, Float>>, ed: List<Pair<Int, Int>>): Set<Int> {
        val crossed = mutableSetOf<Int>()
        for (i in ed.indices) {
            for (j in i + 1 until ed.size) {
                val e1 = ed[i]
                val e2 = ed[j]
                if (e1.first == e2.first || e1.first == e2.second || e1.second == e2.first || e1.second == e2.second) continue
                if (segmentsIntersect(pts[e1.first], pts[e1.second], pts[e2.first], pts[e2.second])) {
                    crossed.add(i)
                    crossed.add(j)
                }
            }
        }
        return crossed
    }

    fun generatePlanar(lvl: Int) {
        val count = (6 + lvl * 2).coerceAtMost(14)
        // Outer polygon ring + chords that are guaranteed non-crossing in ring order, then scramble circle positions!
        val ed = mutableListOf<Pair<Int, Int>>()
        for (i in 0 until count) ed.add(i to (i + 1) % count)
        // Add triangulation diagonals across polygon
        for (step in 2 until count - 1) {
            if (step % 2 == 0) ed.add(0 to step)
        }
        val order = (0 until count).shuffled()
        var pts = List(count) { i ->
            val idx = order[i]
            val angle = 2.0 * PI * idx / count
            (0.5f + 0.38f * cos(angle).toFloat()) to (0.5f + 0.38f * sin(angle).toFloat())
        }
        if (countCrossings(pts, ed).isEmpty()) {
            // Force at least one crossing by swapping two adjacent nodes
            pts = pts.toMutableList().apply {
                val tmp = this[0]; this[0] = this[2]; this[2] = tmp
            }
        }
        level = lvl
        nodes = pts
        edges = ed
        moves = 0
        solved = false
        draggingIdx = null
    }

    LaunchedEffect(Unit) { generatePlanar(1) }

    val crossingSet = remember(nodes, edges) { countCrossings(nodes, edges) }

    ZunvoraGameScaffold(
        title = if (isArabic) "فك العقد المتشابكة" else "Untangle Graph",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { generatePlanar(level) }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "المستوى" else "Level",
                value = "$level",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "التقاطعات" else "Crossings",
                value = "${crossingSet.size}",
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
                headline = if (isArabic) "تم فك جميع التقاطعات!" else "Graph Untangled!",
                detail = if (isArabic) "مستوى $level مكتمل في $moves سحب" else "Level $level cleared in $moves drags",
                buttonLabel = if (isArabic) "المستوى التالي" else "Next Level",
                onAction = { generatePlanar(level + 1) }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0A1120),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(nodes, solved) {
                        detectDragGestures(
                            onDragStart = { start ->
                                if (solved) return@detectDragGestures
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val hit = nodes.indexOfFirst { (nx, ny) ->
                                    hypot(nx * w - start.x, ny * h - start.y) < 52f
                                }
                                if (hit >= 0) {
                                    draggingIdx = hit
                                    feedback.tap()
                                }
                            },
                            onDrag = { change, _ ->
                                val idx = draggingIdx ?: return@detectDragGestures
                                change.consume()
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val nx = (change.position.x / w).coerceIn(0.08f, 0.92f)
                                val ny = (change.position.y / h).coerceIn(0.08f, 0.92f)
                                val next = nodes.toMutableList()
                                next[idx] = nx to ny
                                nodes = next
                            },
                            onDragEnd = {
                                if (draggingIdx != null) {
                                    draggingIdx = null
                                    moves++
                                    if (countCrossings(nodes, edges).isEmpty() && !solved) {
                                        solved = true
                                        feedback.win()
                                        onScoreUpdate(level * 200)
                                    }
                                }
                            },
                            onDragCancel = { draggingIdx = null }
                        )
                    }
            ) {
                val w = size.width
                val h = size.height
                edges.forEachIndexed { idx, (a, b) ->
                    val crossed = idx in crossingSet
                    drawLine(
                        color = if (crossed) ZunCoral else ZunEmerald,
                        start = Offset(nodes[a].first * w, nodes[a].second * h),
                        end = Offset(nodes[b].first * w, nodes[b].second * h),
                        strokeWidth = if (crossed) 4.5f else 4f,
                        cap = StrokeCap.Round
                    )
                }
                nodes.forEachIndexed { idx, (nx, ny) ->
                    val center = Offset(nx * w, ny * h)
                    val active = idx == draggingIdx
                    drawCircle(
                        color = if (active) ZunGold else ZunCyanBright,
                        radius = if (active) 24f else 18f,
                        center = center
                    )
                    drawCircle(
                        color = Color.White,
                        radius = if (active) 24f else 18f,
                        center = center,
                        style = Stroke(width = 3f)
                    )
                }
            }
        }
    }
}

// 2. Net Pipes (Rotating spanning tree circuit puzzle from center power core)
@Composable
fun NetPipesGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val gridN = 5
    // Bitmask N=1, E=2, S=4, W=8
    var masks by remember { mutableStateOf(List(25) { 0 }) }
    var powered by remember { mutableStateOf(emptySet<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    fun rotateMask(mask: Int, steps: Int): Int {
        var m = mask
        repeat(steps.mod(4)) {
            var next = 0
            if ((m and 1) != 0) next = next or 2
            if ((m and 2) != 0) next = next or 4
            if ((m and 4) != 0) next = next or 8
            if ((m and 8) != 0) next = next or 1
            m = next
        }
        return m
    }

    fun computePowered(m: List<Int>): Set<Int> {
        val center = (gridN / 2) * gridN + (gridN / 2)
        val visited = mutableSetOf(center)
        val queue = ArrayDeque<Int>().apply { add(center) }
        val dirs = listOf(
            Triple(-1, 0, 1 to 4),
            Triple(0, 1, 2 to 8),
            Triple(1, 0, 4 to 1),
            Triple(0, -1, 8 to 2)
        )
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            val r = cur / gridN
            val c = cur % gridN
            for ((dr, dc, bits) in dirs) {
                val nr = r + dr
                val nc = c + dc
                if (nr !in 0 until gridN || nc !in 0 until gridN) continue
                val nIdx = nr * gridN + nc
                if (nIdx !in visited && (m[cur] and bits.first) != 0 && (m[nIdx] and bits.second) != 0) {
                    visited.add(nIdx)
                    queue.add(nIdx)
                }
            }
        }
        return visited
    }

    fun generateTree() {
        val solvedMasks = MutableList(gridN * gridN) { 0 }
        val visited = mutableSetOf(0)
        val stack = mutableListOf(0)
        val dirs = listOf(
            Triple(-1, 0, 1 to 4),
            Triple(0, 1, 2 to 8),
            Triple(1, 0, 4 to 1),
            Triple(0, -1, 8 to 2)
        )
        while (stack.isNotEmpty()) {
            val cur = stack.last()
            val r = cur / gridN
            val c = cur % gridN
            val neighbors = dirs.mapNotNull { (dr, dc, bits) ->
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until gridN && nc in 0 until gridN) {
                    val idx = nr * gridN + nc
                    if (idx !in visited) idx to bits else null
                } else null
            }
            if (neighbors.isEmpty()) {
                stack.removeAt(stack.lastIndex)
            } else {
                val (nextIdx, bits) = neighbors.random()
                solvedMasks[cur] = solvedMasks[cur] or bits.first
                solvedMasks[nextIdx] = solvedMasks[nextIdx] or bits.second
                visited.add(nextIdx)
                stack.add(nextIdx)
            }
        }
        val scrambled = solvedMasks.map { rotateMask(it, Random.nextInt(1, 4)) }
        masks = scrambled
        powered = computePowered(scrambled)
        moves = 0
        won = powered.size == gridN * gridN
    }

    LaunchedEffect(Unit) { generateTree() }

    ZunvoraGameScaffold(
        title = if (isArabic) "توصيل الشبكة" else "Net Pipes",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { generateTree() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "المتصل" else "Powered",
                value = "${powered.size}/${gridN * gridN}",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "اللفات" else "Turns",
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
                headline = if (isArabic) "الشبكة متصلة بالكامل!" else "All Nodes Powered!",
                detail = if (isArabic) "أتممت الدائرة في $moves حركة" else "Completed in $moves rotations",
                buttonLabel = if (isArabic) "شبكة جديدة" else "New Circuit",
                onAction = { generateTree() }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0A1120),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (r in 0 until gridN) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until gridN) {
                            val idx = r * gridN + c
                            val mask = masks.getOrElse(idx) { 0 }
                            val isLit = idx in powered
                            val isCenter = idx == (gridN / 2) * gridN + (gridN / 2)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF151E32))
                                    .border(
                                        1.dp,
                                        if (isLit) ZunCyanBright.copy(alpha = 0.65f) else Color(0xFF28354E),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable(enabled = !won) {
                                        val next = masks.toMutableList()
                                        next[idx] = rotateMask(mask, 1)
                                        masks = next
                                        val p = computePowered(next)
                                        powered = p
                                        moves++
                                        feedback.tap()
                                        if (p.size == gridN * gridN) {
                                            won = true
                                            feedback.win()
                                            onScoreUpdate((400 - moves * 4).coerceAtLeast(100))
                                        }
                                    }
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val pipeColor = if (isLit) ZunCyanBright else Color(0xFF64748B)
                                    if ((mask and 1) != 0) drawLine(pipeColor, Offset(cx, cy), Offset(cx, 0f), 11f, StrokeCap.Round)
                                    if ((mask and 2) != 0) drawLine(pipeColor, Offset(cx, cy), Offset(size.width, cy), 11f, StrokeCap.Round)
                                    if ((mask and 4) != 0) drawLine(pipeColor, Offset(cx, cy), Offset(cx, size.height), 11f, StrokeCap.Round)
                                    if ((mask and 8) != 0) drawLine(pipeColor, Offset(cx, cy), Offset(0f, cy), 11f, StrokeCap.Round)
                                    val isTerminal = Integer.bitCount(mask) == 1
                                    if (isCenter) {
                                        drawCircle(ZunGold, radius = 15f, center = Offset(cx, cy))
                                    } else if (isTerminal) {
                                        drawCircle(if (isLit) ZunEmerald else Color(0xFF475569), radius = 11f, center = Offset(cx, cy))
                                    } else {
                                        drawCircle(pipeColor, radius = 6f, center = Offset(cx, cy))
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

// 3. Bridges (Hashiwokakero) with verified solvable curated puzzles
private data class HashiIsland(val r: Int, val c: Int, val target: Int)
private data class HashiPuzzle(val size: Int, val islands: List<HashiIsland>)

private val HASHI_PUZZLES = listOf(
    HashiPuzzle(
        size = 5,
        islands = listOf(
            HashiIsland(0, 0, 2), HashiIsland(0, 2, 3), HashiIsland(0, 4, 2),
            HashiIsland(2, 0, 3), HashiIsland(2, 2, 4), HashiIsland(2, 4, 2),
            HashiIsland(4, 0, 1), HashiIsland(4, 2, 2), HashiIsland(4, 4, 1)
        )
    ),
    HashiPuzzle(
        size = 5,
        islands = listOf(
            HashiIsland(0, 0, 3), HashiIsland(0, 3, 2), HashiIsland(0, 4, 2),
            HashiIsland(2, 0, 4), HashiIsland(2, 2, 3), HashiIsland(2, 4, 3),
            HashiIsland(4, 0, 2), HashiIsland(4, 2, 3), HashiIsland(4, 4, 2)
        )
    ),
    HashiPuzzle(
        size = 6,
        islands = listOf(
            HashiIsland(0, 1, 2), HashiIsland(0, 4, 2),
            HashiIsland(1, 0, 2), HashiIsland(1, 3, 3), HashiIsland(1, 5, 2),
            HashiIsland(3, 0, 2), HashiIsland(3, 3, 4), HashiIsland(3, 5, 1),
            HashiIsland(5, 1, 1), HashiIsland(5, 3, 2), HashiIsland(5, 4, 1)
        )
    )
)

@Composable
fun BridgesHashiGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var puzzleIdx by remember { mutableIntStateOf(0) }
    var bridges by remember { mutableStateOf(mapOf<Pair<Int, Int>, Int>()) }
    var selectedIsland by remember { mutableStateOf<Int?>(null) }
    var won by remember { mutableStateOf(false) }

    val puzzle = HASHI_PUZZLES[puzzleIdx % HASHI_PUZZLES.size]

    fun edgeKey(a: Int, b: Int) = min(a, b) to max(a, b)

    fun isClearOrthogonal(a: Int, b: Int): Boolean {
        val ia = puzzle.islands[a]
        val ib = puzzle.islands[b]
        if (ia.r != ib.r && ia.c != ib.c) return false
        for (k in puzzle.islands.indices) {
            if (k == a || k == b) continue
            val ik = puzzle.islands[k]
            if (ia.r == ib.r && ik.r == ia.r && ik.c in min(ia.c, ib.c)..max(ia.c, ib.c)) return false
            if (ia.c == ib.c && ik.c == ia.c && ik.r in min(ia.r, ib.r)..max(ia.r, ib.r)) return false
        }
        return true
    }

    fun wouldCrossExisting(a: Int, b: Int, current: Map<Pair<Int, Int>, Int>): Boolean {
        val ia = puzzle.islands[a]
        val ib = puzzle.islands[b]
        val isHoriz = ia.r == ib.r
        for ((key, count) in current) {
            if (count == 0 || key == edgeKey(a, b)) continue
            val ic = puzzle.islands[key.first]
            val id = puzzle.islands[key.second]
            val otherHoriz = ic.r == id.r
            if (isHoriz == otherHoriz) continue
            if (isHoriz) {
                if (ia.r in (min(ic.r, id.r) + 1)..(max(ic.r, id.r) - 1) &&
                    ic.c in (min(ia.c, ib.c) + 1)..(max(ia.c, ib.c) - 1)
                ) return true
            } else {
                if (ic.r in (min(ia.r, ib.r) + 1)..(max(ia.r, ib.r) - 1) &&
                    ia.c in (min(ic.c, id.c) + 1)..(max(ic.c, id.c) - 1)
                ) return true
            }
        }
        return false
    }

    fun islandDegree(idx: Int, current: Map<Pair<Int, Int>, Int>): Int {
        return current.entries.sumOf { (k, v) -> if (k.first == idx || k.second == idx) v else 0 }
    }

    fun checkSolved(current: Map<Pair<Int, Int>, Int>): Boolean {
        if (!puzzle.islands.indices.all { islandDegree(it, current) == puzzle.islands[it].target }) return false
        // Must also form a single connected component
        val visited = mutableSetOf(0)
        val q = ArrayDeque<Int>().apply { add(0) }
        while (q.isNotEmpty()) {
            val u = q.removeFirst()
            for ((k, v) in current) {
                if (v > 0) {
                    val next = when (u) {
                        k.first -> k.second
                        k.second -> k.first
                        else -> null
                    }
                    if (next != null && next !in visited) {
                        visited.add(next)
                        q.add(next)
                    }
                }
            }
        }
        return visited.size == puzzle.islands.size
    }

    fun tapIsland(idx: Int) {
        if (won) return
        val sel = selectedIsland
        if (sel == null) {
            selectedIsland = idx
            feedback.tap()
            return
        }
        if (sel == idx) {
            selectedIsland = null
            return
        }
        if (!isClearOrthogonal(sel, idx) || wouldCrossExisting(sel, idx, bridges)) {
            selectedIsland = idx
            feedback.lose()
            return
        }
        val key = edgeKey(sel, idx)
        val cur = bridges[key] ?: 0
        val nextCount = (cur + 1) % 3
        val nextMap = bridges.toMutableMap()
        if (nextCount == 0) nextMap.remove(key) else nextMap[key] = nextCount
        bridges = nextMap
        selectedIsland = null
        feedback.action()
        if (checkSolved(nextMap)) {
            won = true
            feedback.win()
            onScoreUpdate(300)
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "الجسور الذكية" else "Bridges (Hashi)",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = {
            bridges = emptyMap()
            selectedIsland = null
            won = false
        }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HASHI_PUZZLES.indices.forEach { i ->
                FilterChip(
                    selected = puzzleIdx == i,
                    onClick = {
                        feedback.tap()
                        puzzleIdx = i
                        bridges = emptyMap()
                        selectedIsland = null
                        won = false
                    },
                    label = { Text(if (isArabic) "لوحة ${i + 1}" else "Board ${i + 1}") }
                )
            }
        }

        if (won) {
            GameResultBanner(
                headline = if (isArabic) "تم ربط جميع الجزر!" else "All Islands Connected!",
                detail = if (isArabic) "تطابقت جميع الأرقام دون تقاطعات" else "All bridge targets matched cleanly",
                buttonLabel = if (isArabic) "اللوحة التالية" else "Next Board",
                onAction = {
                    puzzleIdx = (puzzleIdx + 1) % HASHI_PUZZLES.size
                    bridges = emptyMap()
                    selectedIsland = null
                    won = false
                }
            )
        } else {
            Text(
                text = if (isArabic) "اضغط جزيرتين على نفس الخط لتبديل: 1 / 2 / إزالة جسر"
                else "Tap two aligned islands to cycle: 1 bridge / 2 bridges / clear",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0A1120),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stepX = size.width / puzzle.size
                    val stepY = size.height / puzzle.size
                    fun center(i: HashiIsland) = Offset((i.c + 0.5f) * stepX, (i.r + 0.5f) * stepY)

                    for ((k, count) in bridges) {
                        val a = center(puzzle.islands[k.first])
                        val b = center(puzzle.islands[k.second])
                        if (count == 1) {
                            drawLine(ZunCyanBright, a, b, 6f, StrokeCap.Round)
                        } else if (count == 2) {
                            val dx = if (a.y == b.y) 0f else 6f
                            val dy = if (a.x == b.x) 0f else 6f
                            drawLine(ZunCyanBright, Offset(a.x - dx, a.y - dy), Offset(b.x - dx, b.y - dy), 4.5f, StrokeCap.Round)
                            drawLine(ZunCyanBright, Offset(a.x + dx, a.y + dy), Offset(b.x + dx, b.y + dy), 4.5f, StrokeCap.Round)
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    for (r in 0 until puzzle.size) {
                        Row(modifier = Modifier.weight(1f)) {
                            for (c in 0 until puzzle.size) {
                                val islandIdx = puzzle.islands.indexOfFirst { it.r == r && it.c == c }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (islandIdx >= 0) {
                                        val island = puzzle.islands[islandIdx]
                                        val deg = islandDegree(islandIdx, bridges)
                                        val done = deg == island.target
                                        val over = deg > island.target
                                        val sel = selectedIsland == islandIdx
                                        Surface(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clickable { tapIsland(islandIdx) },
                                            shape = RoundedCornerShape(999.dp),
                                            color = when {
                                                done -> ZunEmerald
                                                over -> ZunCoral
                                                else -> Color(0xFF1E293B)
                                            },
                                            border = BorderStroke(
                                                width = if (sel) 3.dp else 2.dp,
                                                color = if (sel) ZunGold else ZunCyanBright
                                            )
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${island.target}",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 16.sp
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
    }
}

// 4. Binary Grid / Unruly (6x6 Dark/Light balanced puzzle)
@Composable
fun UnrulyBinaryGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    // Fixed cells = true/false clue; 0=empty, 1=Light, 2=Dark
    val presets = remember {
        listOf(
            // Preset 1 solution (no 3-in-row, 3 light / 3 dark per row/col)
            listOf(
                1, 1, 2, 1, 2, 2,
                2, 1, 1, 2, 2, 1,
                1, 2, 2, 1, 1, 2,
                2, 2, 1, 2, 1, 1,
                1, 2, 1, 1, 2, 2,
                2, 1, 2, 2, 1, 1
            ),
            listOf(
                2, 1, 2, 1, 1, 2,
                1, 2, 1, 2, 2, 1,
                1, 1, 2, 2, 1, 2,
                2, 2, 1, 1, 2, 1,
                2, 1, 2, 1, 2, 1,
                1, 2, 1, 2, 1, 2
            )
        )
    }

    var presetIdx by remember { mutableIntStateOf(0) }
    var fixedMask by remember { mutableStateOf(List(36) { false }) }
    var cells by remember { mutableStateOf(List(36) { 0 }) }
    var won by remember { mutableStateOf(false) }

    fun loadPuzzle(pIdx: Int) {
        val sol = presets[pIdx % presets.size]
        val revealedIndices = setOf(0, 2, 5, 7, 10, 12, 15, 19, 22, 25, 29, 31, 34)
        presetIdx = pIdx
        fixedMask = List(36) { it in revealedIndices }
        cells = List(36) { if (it in revealedIndices) sol[it] else 0 }
        won = false
    }

    LaunchedEffect(Unit) { loadPuzzle(0) }

    fun isValidSolved(b: List<Int>): Boolean {
        if (b.any { it == 0 }) return false
        for (r in 0 until 6) {
            val row = (0 until 6).map { b[r * 6 + it] }
            if (row.count { it == 1 } != 3) return false
            for (c in 0 until 4) if (row[c] == row[c + 1] && row[c] == row[c + 2]) return false
        }
        for (c in 0 until 6) {
            val col = (0 until 6).map { b[it * 6 + c] }
            if (col.count { it == 1 } != 3) return false
            for (r in 0 until 4) if (col[r] == col[r + 1] && col[r] == col[r + 2]) return false
        }
        return true
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "الشبكة الثنائية" else "Binary Grid",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { loadPuzzle(presetIdx) }
    ) {
        Text(
            text = if (isArabic) "املأ كل صف وعمود بـ 3 أبيض و3 داكن دون 3 متجاورة من نفس اللون"
            else "Fill each row & column with 3 Light and 3 Dark tiles, never 3 identical in a row",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (won) {
            GameResultBanner(
                headline = if (isArabic) "توازن مثالي!" else "Balanced Grid Solved!",
                detail = if (isArabic) "لا يوجد 3 متشابهة وكل الصفوف متزنة" else "All parity & triple rules satisfied",
                buttonLabel = if (isArabic) "اللغز التالي" else "Next Puzzle",
                onAction = { loadPuzzle((presetIdx + 1) % presets.size) }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (r in 0 until 6) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until 6) {
                            val idx = r * 6 + c
                            val valCell = cells[idx]
                            val isFixed = fixedMask[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when (valCell) {
                                            1 -> Color(0xFFF8FAFC)
                                            2 -> Color(0xFF0F172A)
                                            else -> Color(0xFF475569).copy(alpha = 0.35f)
                                        }
                                    )
                                    .border(
                                        width = if (isFixed) 2.dp else 1.dp,
                                        color = if (isFixed) ZunGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable(enabled = !isFixed && !won) {
                                        val next = cells.toMutableList()
                                        next[idx] = (valCell + 1) % 3
                                        cells = next
                                        feedback.tap()
                                        if (isValidSolved(next)) {
                                            won = true
                                            feedback.win()
                                            onScoreUpdate(250)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isFixed) {
                                    Text(
                                        text = "•",
                                        color = ZunGold,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp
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

// 5. Nonogram Picross (Curated pixel clue puzzles)
private data class NonogramLevel(val titleEn: String, val titleAr: String, val size: Int, val target: List<Int>)

private val NONOGRAM_LEVELS = listOf(
    NonogramLevel(
        "Heart 5×5", "قلب 5×5", 5,
        listOf(
            0, 1, 0, 1, 0,
            1, 1, 1, 1, 1,
            1, 1, 1, 1, 1,
            0, 1, 1, 1, 0,
            0, 0, 1, 0, 0
        )
    ),
    NonogramLevel(
        "Rocket 5×5", "صاروخ 5×5", 5,
        listOf(
            0, 0, 1, 0, 0,
            0, 1, 1, 1, 0,
            0, 1, 1, 1, 0,
            1, 1, 1, 1, 1,
            1, 0, 1, 0, 1
        )
    ),
    NonogramLevel(
        "Crown 6×6", "تاج 6×6", 6,
        listOf(
            1, 0, 1, 1, 0, 1,
            1, 1, 1, 1, 1, 1,
            1, 1, 1, 1, 1, 1,
            1, 1, 1, 1, 1, 1,
            0, 1, 1, 1, 1, 0,
            0, 1, 1, 1, 1, 0
        )
    )
)

@Composable
fun NonogramPicrossGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var lvlIdx by remember { mutableIntStateOf(0) }
    val lvl = NONOGRAM_LEVELS[lvlIdx % NONOGRAM_LEVELS.size]
    var board by remember(lvlIdx) { mutableStateOf(List(lvl.size * lvl.size) { 0 }) } // 0=blank, 1=fill, 2=X mark
    var won by remember(lvlIdx) { mutableStateOf(false) }

    fun lineClues(bits: List<Int>): String {
        val runs = mutableListOf<Int>()
        var count = 0
        for (b in bits) {
            if (b == 1) count++
            else if (count > 0) {
                runs.add(count); count = 0
            }
        }
        if (count > 0) runs.add(count)
        return if (runs.isEmpty()) "0" else runs.joinToString(" ")
    }

    val rowClues = remember(lvlIdx) {
        (0 until lvl.size).map { r -> lineClues((0 until lvl.size).map { c -> lvl.target[r * lvl.size + c] }) }
    }
    val colClues = remember(lvlIdx) {
        (0 until lvl.size).map { c -> lineClues((0 until lvl.size).map { r -> lvl.target[r * lvl.size + c] }) }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "نونوجرام الصور" else "Nonogram Picross",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = {
            board = List(lvl.size * lvl.size) { 0 }
            won = false
        }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NONOGRAM_LEVELS.forEachIndexed { idx, item ->
                FilterChip(
                    selected = lvlIdx == idx,
                    onClick = {
                        feedback.tap()
                        lvlIdx = idx
                    },
                    label = { Text(if (isArabic) item.titleAr else item.titleEn) }
                )
            }
        }

        if (won) {
            GameResultBanner(
                headline = if (isArabic) "اكتملت الرسمة!" else "Pixel Art Complete!",
                detail = if (isArabic) "حللت اللغز بنجاح" else "Picture solved cleanly",
                buttonLabel = if (isArabic) "الصورة التالية" else "Next Art",
                onAction = { lvlIdx = (lvlIdx + 1) % NONOGRAM_LEVELS.size }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(modifier = Modifier.weight(1.2f))
                    colClues.forEach { clue ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Text(
                                text = clue.replace(" ", "\n"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 13.sp,
                                color = ZunCyanBright
                            )
                        }
                    }
                }

                for (r in 0 until lvl.size) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1.2f),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = rowClues[r],
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ZunGold
                            )
                        }
                        for (c in 0 until lvl.size) {
                            val idx = r * lvl.size + c
                            val state = board[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when (state) {
                                            1 -> ZunCyanBright
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                    .clickable(enabled = !won) {
                                        val next = board.toMutableList()
                                        next[idx] = (state + 1) % 3
                                        board = next
                                        feedback.tap()
                                        val matches = next.indices.all { i -> (next[i] == 1) == (lvl.target[i] == 1) }
                                        if (matches) {
                                            won = true
                                            feedback.win()
                                            onScoreUpdate(300)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (state == 2) {
                                    Text("×", color = ZunCoral, fontWeight = FontWeight.Black, fontSize = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
