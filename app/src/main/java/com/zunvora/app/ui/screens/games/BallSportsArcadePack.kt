package com.zunvora.app.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zunvora.app.ui.LocalZunvoraFeedback
import com.zunvora.app.ui.theme.ZunCoral
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunEmerald
import com.zunvora.app.ui.theme.ZunGold
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

// 1. Brick Blast (Mostafa/Brick-Blast inspired paddle & colored HP bricks)
private data class BlastBrick(val r: Int, val c: Int, val hp: Int)

@Composable
fun BrickBlastGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val cols = 6
    val rows = 5
    var paddleX by remember { mutableFloatStateOf(0.5f) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.80f) }
    var vx by remember { mutableFloatStateOf(0.011f) }
    var vy by remember { mutableFloatStateOf(-0.013f) }
    var bricks by remember { mutableStateOf(listOf<BlastBrick>()) }
    var stage by remember { mutableIntStateOf(1) }
    var lives by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }

    fun spawnStage(st: Int) {
        val list = mutableListOf<BlastBrick>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                list.add(BlastBrick(r, c, hp = if (r < 2 && st > 1) 2 else 1))
            }
        }
        bricks = list
        ballX = 0.5f; ballY = 0.80f
        vx = (if (Random.nextBoolean()) 1 else -1) * 0.011f
        vy = -0.013f
    }

    LaunchedEffect(Unit) { spawnStage(1) }

    LaunchedEffect(over, stage) {
        while (!over) {
            delay(16)
            var nx = ballX + vx
            var ny = ballY + vy
            if (nx < 0.03f || nx > 0.97f) {
                vx = -vx; nx = nx.coerceIn(0.03f, 0.97f)
            }
            if (ny < 0.03f) {
                vy = -vy; ny = 0.03f
            }
            // Paddle at y = 0.88f
            if (vy > 0f && ny in 0.86f..0.90f && abs(nx - paddleX) < 0.14f) {
                vy = -abs(vy)
                vx = ((nx - paddleX) / 0.14f) * 0.017f
                feedback.tap()
            }
            // Bricks hit
            val nextBricks = bricks.toMutableList()
            var hitIdx = -1
            val bw = 1f / cols
            val bh = 0.06f
            for (i in nextBricks.indices) {
                val b = nextBricks[i]
                val bx1 = b.c * bw + 0.01f
                val bx2 = (b.c + 1) * bw - 0.01f
                val by1 = 0.08f + b.r * bh + 0.006f
                val by2 = 0.08f + (b.r + 1) * bh - 0.006f
                if (nx in bx1..bx2 && ny in by1..by2) {
                    hitIdx = i
                    break
                }
            }
            if (hitIdx >= 0) {
                val b = nextBricks[hitIdx]
                vy = -vy
                score += 20
                feedback.score()
                if (b.hp > 1) {
                    nextBricks[hitIdx] = b.copy(hp = b.hp - 1)
                } else {
                    nextBricks.removeAt(hitIdx)
                }
                bricks = nextBricks
                if (nextBricks.isEmpty()) {
                    stage++
                    onScoreUpdate(score)
                    spawnStage(stage)
                    continue
                }
            }
            if (ny > 0.98f) {
                lives--
                feedback.lose()
                if (lives <= 0) {
                    over = true
                    onScoreUpdate(score)
                } else {
                    nx = paddleX; ny = 0.80f; vy = -0.013f
                }
            }
            ballX = nx; ballY = ny
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "تحطيم الطوب" else "Brick Blast",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = {
            stage = 1; lives = 3; score = 0; over = false; spawnStage(1)
        }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(label = if (isArabic) "النقاط" else "Score", value = "$score", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "المرحلة" else "Stage", value = "$stage ❤️$lives", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الأفضل" else "Best", value = "$bestScore", modifier = Modifier.weight(1f))
        }

        if (over) {
            GameResultBanner(
                headline = if (isArabic) "انتهت اللعبة!" else "Game Over!",
                detail = if (isArabic) "النتيجة: $score (المرحلة $stage)" else "Score: $score (Stage $stage)",
                buttonLabel = if (isArabic) "جولة جديدة" else "Play Again",
                onAction = { stage = 1; lives = 3; score = 0; over = false; spawnStage(1) }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        paddleX = (change.position.x / size.width).coerceIn(0.12f, 0.88f)
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0A1120)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val rowColors = listOf(ZunCoral, ZunGold, ZunEmerald, ZunCyanBright, Color(0xFFA855F7))
                val bw = w / cols
                val bh = h * 0.06f
                bricks.forEach { b ->
                    val col = if (b.hp > 1) Color.White else rowColors[b.r % rowColors.size]
                    drawRoundRect(
                        color = col,
                        topLeft = Offset(b.c * bw + 6f, h * 0.08f + b.r * bh + 4f),
                        size = Size(bw - 12f, bh - 8f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
                drawRoundRect(
                    color = ZunCyanBright,
                    topLeft = Offset(paddleX * w - w * 0.12f, h * 0.88f),
                    size = Size(w * 0.24f, 18f),
                    cornerRadius = CornerRadius(9f, 9f)
                )
                drawCircle(ZunGold, radius = 14f, center = Offset(ballX * w, ballY * h))
            }
        }
    }
}

// 2. Penalty Striker (Swipe-to-curve 5-kick soccer shootout vs diving keeper)
@Composable
fun PenaltyStrikerGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var kickNum by remember { mutableIntStateOf(1) }
    var goals by remember { mutableIntStateOf(0) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.82f) }
    var keeperX by remember { mutableFloatStateOf(0.5f) }
    var shooting by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf<String?>(null) }

    fun reset() {
        kickNum = 1; goals = 0; ballX = 0.5f; ballY = 0.82f; keeperX = 0.5f
        shooting = false; banner = null
    }

    fun shoot(targetX: Float) {
        if (shooting || kickNum > 5) return
        shooting = true
        banner = null
        val clampedTarget = targetX.coerceIn(0.18f, 0.82f)
        val keeperTarget = listOf(0.24f, 0.50f, 0.76f).random()
        feedback.action()

        // Run shot trajectory coroutine-free via launched state? UseLaunchedEffect trigger instead:
        ballX = clampedTarget
        ballY = 0.25f
        keeperX = keeperTarget
        val saved = abs(clampedTarget - keeperTarget) < 0.14f
        if (saved) {
            feedback.lose()
            banner = if (isArabic) "تصدى لها الحارس!" else "Saved by Keeper!"
        } else {
            goals++
            feedback.win()
            banner = if (isArabic) "جووول رائع!" else "GOAL!"
        }
        if (kickNum == 5) {
            onScoreUpdate(goals * 100)
        }
        kickNum++
        shooting = false
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "ركلات الترجيح" else "Penalty Striker",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { reset() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(label = if (isArabic) "الأهداف" else "Goals", value = "$goals", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الركلة" else "Kick", value = "${kickNum.coerceAtMost(5)}/5", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الأفضل" else "Best", value = "$bestScore", modifier = Modifier.weight(1f))
        }

        if (kickNum > 5) {
            GameResultBanner(
                headline = if (goals >= 3) (if (isArabic) "فزت بالكأس!" else "Cup Winner!") else (if (isArabic) "انتهت الركلات" else "Shootout Over"),
                detail = if (isArabic) "سجلت $goals من 5 ركلات" else "Scored $goals out of 5",
                buttonLabel = if (isArabic) "جولة جديدة" else "New Shootout",
                onAction = { reset() }
            )
        } else if (banner != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = banner!!,
                    modifier = Modifier.padding(10.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(kickNum) {
                    detectTapGestures { offset ->
                        if (kickNum <= 5) {
                            shoot(offset.x / size.width)
                        }
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF064E3B)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Goal frame
                val gx1 = w * 0.14f
                val gx2 = w * 0.86f
                val gy = h * 0.16f
                val gh = h * 0.16f
                drawRect(Color.White.copy(alpha = 0.12f), Offset(gx1, gy), Size(gx2 - gx1, gh))
                drawRect(Color.White, Offset(gx1, gy), Size(gx2 - gx1, gh), style = Stroke(8f))
                // Keeper
                drawRoundRect(
                    ZunGold,
                    topLeft = Offset(keeperX * w - 34f, gy + gh * 0.3f),
                    size = Size(68f, gh * 0.65f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // Ball
                drawCircle(Color.White, radius = 22f, center = Offset(ballX * w, ballY * h))
                drawCircle(Color(0xFF0F172A), radius = 10f, center = Offset(ballX * w, ballY * h))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { shoot(0.22f) }, enabled = kickNum <= 5, modifier = Modifier.weight(1f)) {
                Text(if (isArabic) "الزاوية اليسرى" else "Left Corner")
            }
            Button(onClick = { shoot(0.50f) }, enabled = kickNum <= 5, modifier = Modifier.weight(1f)) {
                Text(if (isArabic) "المنتصف" else "Center")
            }
            Button(onClick = { shoot(0.78f) }, enabled = kickNum <= 5, modifier = Modifier.weight(1f)) {
                Text(if (isArabic) "الزاوية اليمنى" else "Right Corner")
            }
        }
    }
}

// 3. Hoop Swish (Arc Basketball Physics)
@Composable
fun HoopSwishGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var hoopX by remember { mutableFloatStateOf(0.5f) }
    var hoopDir by remember { mutableFloatStateOf(0.004f) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.84f) }
    var vx by remember { mutableFloatStateOf(0f) }
    var vy by remember { mutableFloatStateOf(0f) }
    var inAir by remember { mutableStateOf(false) }
    var scoredThisShot by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var shotsLeft by remember { mutableIntStateOf(10) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16)
            hoopX += hoopDir
            if (hoopX < 0.24f || hoopX > 0.76f) hoopDir = -hoopDir

            if (inAir) {
                ballX += vx
                ballY += vy
                vy += 0.0014f
                if (!scoredThisShot && vy > 0f && abs(ballY - 0.28f) < 0.04f && abs(ballX - hoopX) < 0.08f) {
                    scoredThisShot = true
                    score += 50
                    feedback.win()
                    onScoreUpdate(score)
                }
                if (ballY > 0.94f || ballX < 0.02f || ballX > 0.98f) {
                    inAir = false
                    scoredThisShot = false
                    ballX = 0.5f; ballY = 0.84f
                    if (shotsLeft > 0) shotsLeft--
                }
            }
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "رميات السلة" else "Hoop Swish",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { score = 0; shotsLeft = 10; inAir = false; ballX = 0.5f; ballY = 0.84f }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(label = if (isArabic) "النقاط" else "Score", value = "$score", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الكرات" else "Balls", value = "$shotsLeft", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الأفضل" else "Best", value = "$bestScore", modifier = Modifier.weight(1f))
        }

        if (shotsLeft == 0 && !inAir) {
            GameResultBanner(
                headline = if (isArabic) "انتهت الكرات!" else "Session Done!",
                detail = if (isArabic) "مجموع نقاطك: $score" else "Total Score: $score",
                buttonLabel = if (isArabic) "العب مجددًا" else "Play Again",
                onAction = { score = 0; shotsLeft = 10; ballX = 0.5f; ballY = 0.84f }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(shotsLeft, inAir) {
                    detectTapGestures { offset ->
                        if (inAir || shotsLeft <= 0) return@detectTapGestures
                        val tx = offset.x / size.width
                        vx = (tx - 0.5f) * 0.045f
                        vy = -0.041f
                        inAir = true
                        scoredThisShot = false
                        feedback.action()
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0A1120)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val hx = hoopX * w
                val hy = h * 0.28f
                // Backboard & rim
                drawRoundRect(Color.White.copy(alpha = 0.25f), Offset(hx - 54f, hy - 54f), Size(108f, 64f), CornerRadius(8f, 8f))
                drawLine(ZunCoral, Offset(hx - 40f, hy), Offset(hx + 40f, hy), 9f, StrokeCap.Round)
                // Basketball
                drawCircle(ZunGold, radius = 24f, center = Offset(ballX * w, ballY * h))
                drawCircle(Color(0xFF7C2D12), radius = 24f, center = Offset(ballX * w, ballY * h), style = Stroke(3f))
            }
        }
    }
}

// 4. Strike Bowling (10-Pin Lane Physics)
@Composable
fun StrikeBowlingGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val initialPins = remember {
        listOf(
            0.50f to 0.30f,
            0.44f to 0.24f, 0.56f to 0.24f,
            0.38f to 0.18f, 0.50f to 0.18f, 0.62f to 0.18f,
            0.32f to 0.12f, 0.44f to 0.12f, 0.56f to 0.12f, 0.68f to 0.12f
        )
    }
    var pinsUp by remember { mutableStateOf(List(10) { true }) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.86f) }
    var aimX by remember { mutableFloatStateOf(0.5f) }
    var rolling by remember { mutableStateOf(false) }
    var frame by remember { mutableIntStateOf(1) }
    var ballInFrame by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }

    fun resetMatch() {
        pinsUp = List(10) { true }
        ballX = 0.5f; ballY = 0.86f; aimX = 0.5f; rolling = false
        frame = 1; ballInFrame = 1; score = 0
    }

    LaunchedEffect(rolling) {
        if (!rolling) return@LaunchedEffect
        val vx = (aimX - ballX) * 0.032f
        val vy = -0.024f
        var hitCount = 0
        val currentPins = pinsUp.toMutableList()
        while (ballY > 0.08f) {
            delay(16)
            ballX = (ballX + vx).coerceIn(0.20f, 0.80f)
            ballY += vy
            for (i in initialPins.indices) {
                if (currentPins[i] && hypot(ballX - initialPins[i].first, ballY - initialPins[i].second) < 0.075f) {
                    currentPins[i] = false
                    hitCount++
                    // Chain knock adjacent pin occasionally
                    if (i + 1 < currentPins.size && currentPins[i + 1] && Random.nextBoolean()) {
                        currentPins[i + 1] = false
                        hitCount++
                    }
                    pinsUp = currentPins.toList()
                    feedback.score()
                }
            }
        }
        val frameScore = hitCount * 15 + if (currentPins.none { it }) 30 else 0
        score += frameScore
        onScoreUpdate(score)
        if (currentPins.none { it } || ballInFrame == 2) {
            if (frame < 10) frame++
            ballInFrame = 1
            pinsUp = List(10) { true }
        } else {
            ballInFrame = 2
        }
        ballX = 0.5f; ballY = 0.86f; rolling = false
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "صالة البولينج" else "Strike Bowling",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { resetMatch() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(label = if (isArabic) "النقاط" else "Score", value = "$score", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الشوط" else "Frame", value = "$frame/10", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الأفضل" else "Best", value = "$bestScore", modifier = Modifier.weight(1f))
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(rolling) {
                    detectTapGestures { offset ->
                        if (rolling) return@detectTapGestures
                        aimX = (offset.x / size.width).coerceIn(0.24f, 0.76f)
                        rolling = true
                        feedback.action()
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1F160E)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(Color(0xFF78350F).copy(alpha = 0.4f), Offset(w * 0.18f, 0f), Size(w * 0.64f, h))
                initialPins.forEachIndexed { idx, (px, py) ->
                    if (pinsUp[idx]) {
                        drawCircle(Color.White, radius = 14f, center = Offset(px * w, py * h))
                        drawCircle(ZunCoral, radius = 5f, center = Offset(px * w, py * h))
                    }
                }
                if (!rolling) {
                    drawLine(
                        ZunCyanBright.copy(alpha = 0.55f),
                        Offset(ballX * w, ballY * h),
                        Offset(aimX * w, h * 0.20f),
                        4f
                    )
                }
                drawCircle(ZunCyanBright, radius = 24f, center = Offset(ballX * w, ballY * h))
            }
        }
    }
}

// 5. Mini Golf Putt (5 Holes Pull-Back Putt Physics)
private data class GolfHole(val start: Pair<Float, Float>, val cup: Pair<Float, Float>, val wall: Pair<Float, Float>?)

@Composable
fun MiniGolfPuttGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val holes = remember {
        listOf(
            GolfHole(0.50f to 0.84f, 0.50f to 0.16f, null),
            GolfHole(0.25f to 0.84f, 0.75f to 0.16f, 0.50f to 0.50f),
            GolfHole(0.75f to 0.84f, 0.25f to 0.18f, 0.45f to 0.48f),
            GolfHole(0.20f to 0.84f, 0.80f to 0.18f, 0.50f to 0.35f),
            GolfHole(0.50f to 0.85f, 0.50f to 0.14f, 0.50f to 0.45f)
        )
    }
    var holeIdx by remember { mutableIntStateOf(0) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.84f) }
    var vx by remember { mutableFloatStateOf(0f) }
    var vy by remember { mutableFloatStateOf(0f) }
    var strokes by remember { mutableIntStateOf(0) }
    var totalStrokes by remember { mutableIntStateOf(0) }
    var wonCourse by remember { mutableStateOf(false) }

    fun loadHole(idx: Int) {
        val h = holes[idx % holes.size]
        holeIdx = idx
        ballX = h.start.first; ballY = h.start.second
        vx = 0f; vy = 0f; strokes = 0
    }

    LaunchedEffect(Unit) { loadHole(0) }

    LaunchedEffect(holeIdx, wonCourse) {
        while (!wonCourse) {
            delay(16)
            if (hypot(vx, vy) > 0.0005f) {
                var nx = ballX + vx
                var ny = ballY + vy
                if (nx < 0.06f || nx > 0.94f) {
                    vx = -vx; nx = nx.coerceIn(0.06f, 0.94f)
                }
                if (ny < 0.06f || ny > 0.94f) {
                    vy = -vy; ny = ny.coerceIn(0.06f, 0.94f)
                }
                val wall = holes[holeIdx].wall
                if (wall != null && abs(nx - wall.first) < 0.18f && abs(ny - wall.second) < 0.04f) {
                    vy = -vy
                }
                ballX = nx; ballY = ny
                vx *= 0.975f; vy *= 0.975f
                val cup = holes[holeIdx].cup
                if (hypot(ballX - cup.first, ballY - cup.second) < 0.045f) {
                    vx = 0f; vy = 0f
                    feedback.win()
                    if (holeIdx == holes.lastIndex) {
                        wonCourse = true
                        onScoreUpdate((600 - totalStrokes * 20).coerceAtLeast(100))
                    } else {
                        loadHole(holeIdx + 1)
                    }
                }
            } else {
                vx = 0f; vy = 0f
            }
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "جولف مصغر" else "Mini Golf Putt",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { totalStrokes = 0; wonCourse = false; loadHole(0) }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(label = if (isArabic) "الحفرة" else "Hole", value = "${holeIdx + 1}/${holes.size}", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الضربات" else "Strokes", value = "$totalStrokes", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الأفضل" else "Best", value = "$bestScore", modifier = Modifier.weight(1f))
        }

        if (wonCourse) {
            GameResultBanner(
                headline = if (isArabic) "أتممت جميع الحفر!" else "Course Complete!",
                detail = if (isArabic) "مجموع الضربات: $totalStrokes" else "Total Strokes: $totalStrokes",
                buttonLabel = if (isArabic) "العب مجددًا" else "Play Again",
                onAction = { totalStrokes = 0; wonCourse = false; loadHole(0) }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(wonCourse) {
                    detectTapGestures { offset ->
                        if (wonCourse || hypot(vx, vy) > 0.001f) return@detectTapGestures
                        val tx = offset.x / size.width
                        val ty = offset.y / size.height
                        val dx = tx - ballX
                        val dy = ty - ballY
                        val dist = hypot(dx, dy).coerceAtLeast(0.05f)
                        val spd = (dist * 0.055f).coerceAtMost(0.032f)
                        vx = (dx / dist) * spd
                        vy = (dy / dist) * spd
                        strokes++; totalStrokes++
                        feedback.action()
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF064E3B)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cup = holes[holeIdx].cup
                val wall = holes[holeIdx].wall
                drawCircle(Color.Black, radius = 22f, center = Offset(cup.first * w, cup.second * h))
                drawCircle(ZunGold, radius = 22f, center = Offset(cup.first * w, cup.second * h), style = Stroke(3f))
                if (wall != null) {
                    drawRoundRect(
                        ZunCoral,
                        topLeft = Offset((wall.first - 0.16f) * w, (wall.second - 0.025f) * h),
                        size = Size(w * 0.32f, h * 0.05f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
                drawCircle(Color.White, radius = 14f, center = Offset(ballX * w, ballY * h))
            }
        }
    }
}

// 6. Neon Pinball (Bumpers + Flippers + 3 Balls)
@Composable
fun NeonPinballGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var ballX by remember { mutableFloatStateOf(0.55f) }
    var ballY by remember { mutableFloatStateOf(0.20f) }
    var vx by remember { mutableFloatStateOf(0.007f) }
    var vy by remember { mutableFloatStateOf(0.005f) }
    var leftFlipUp by remember { mutableStateOf(false) }
    var rightFlipUp by remember { mutableStateOf(false) }
    var ballsLeft by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    val bumpers = remember { listOf(0.32f to 0.30f, 0.68f to 0.30f, 0.50f to 0.45f) }

    fun reset() {
        ballX = 0.55f; ballY = 0.20f; vx = 0.007f; vy = 0.005f
        ballsLeft = 3; score = 0
    }

    LaunchedEffect(ballsLeft) {
        while (ballsLeft > 0) {
            delay(16)
            vy += 0.00055f
            ballX += vx
            ballY += vy
            if (ballX < 0.05f) {
                ballX = 0.05f; vx = abs(vx)
            }
            if (ballX > 0.95f) {
                ballX = 0.95f; vx = -abs(vx)
            }
            if (ballY < 0.05f) {
                ballY = 0.05f; vy = abs(vy)
            }
            for ((bx, by) in bumpers) {
                val dx = ballX - bx
                val dy = ballY - by
                val d = hypot(dx, dy)
                if (d < 0.085f && d > 0.001f) {
                    vx = (dx / d) * 0.020f
                    vy = (dy / d) * 0.020f
                    score += 40
                    feedback.score()
                    onScoreUpdate(score)
                }
            }
            // Flipper zone y ~ 0.85f
            if (vy > 0f && ballY in 0.82f..0.88f) {
                val hitLeft = ballX in 0.16f..0.46f && leftFlipUp
                val hitRight = ballX in 0.54f..0.84f && rightFlipUp
                if (hitLeft || hitRight) {
                    vy = -0.028f
                    vx = if (hitLeft) 0.010f else -0.010f
                    score += 15
                    feedback.action()
                }
            }
            if (ballY > 0.98f) {
                ballsLeft--
                feedback.lose()
                if (ballsLeft > 0) {
                    ballX = 0.5f; ballY = 0.18f; vx = (Random.nextFloat() - 0.5f) * 0.015f; vy = 0.004f
                }
            }
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "بينبول نيون" else "Neon Pinball",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { reset() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(label = if (isArabic) "النقاط" else "Score", value = "$score", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الكرات" else "Balls", value = "$ballsLeft", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الأفضل" else "Best", value = "$bestScore", modifier = Modifier.weight(1f))
        }

        if (ballsLeft == 0) {
            GameResultBanner(
                headline = if (isArabic) "انتهت الكرات!" else "Game Over!",
                detail = if (isArabic) "النتيجة: $score" else "Final Score: $score",
                buttonLabel = if (isArabic) "العب مجددًا" else "Play Again",
                onAction = { reset() }
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0A1120)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                bumpers.forEach { (bx, by) ->
                    drawCircle(ZunCoral, radius = w * 0.06f, center = Offset(bx * w, by * h))
                    drawCircle(ZunGold, radius = w * 0.06f, center = Offset(bx * w, by * h), style = Stroke(4f))
                }
                // Flippers
                val ly2 = if (leftFlipUp) 0.77f else 0.87f
                val ry2 = if (rightFlipUp) 0.77f else 0.87f
                drawLine(ZunCyanBright, Offset(w * 0.18f, h * 0.84f), Offset(w * 0.44f, h * ly2), 16f, StrokeCap.Round)
                drawLine(ZunCyanBright, Offset(w * 0.82f, h * 0.84f), Offset(w * 0.56f, h * ry2), 16f, StrokeCap.Round)
                drawCircle(Color.White, radius = 14f, center = Offset(ballX * w, ballY * h))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { leftFlipUp = !leftFlipUp; feedback.tap() },
                modifier = Modifier.weight(1f).height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (leftFlipUp) ZunGold else ZunCyanBright)
            ) {
                Text(if (isArabic) "مضرب يسار ▲" else "LEFT FLIP ▲", color = Color.Black, fontWeight = FontWeight.Black)
            }
            Button(
                onClick = { rightFlipUp = !rightFlipUp; feedback.tap() },
                modifier = Modifier.weight(1f).height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (rightFlipUp) ZunGold else ZunCyanBright)
            ) {
                Text(if (isArabic) "مضرب يمين ▲" else "RIGHT FLIP ▲", color = Color.Black, fontWeight = FontWeight.Black)
            }
        }
    }
}

// 7. Cyber Pong (First-to-7 vertical paddle rally vs AI)
@Composable
fun CyberPongGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var aiX by remember { mutableFloatStateOf(0.5f) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.5f) }
    var vx by remember { mutableFloatStateOf(0.010f) }
    var vy by remember { mutableFloatStateOf(0.012f) }
    var playerPts by remember { mutableIntStateOf(0) }
    var aiPts by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }

    fun reset() {
        playerPts = 0; aiPts = 0; ballX = 0.5f; ballY = 0.5f; vx = 0.010f; vy = 0.012f; over = false
    }

    LaunchedEffect(over) {
        while (!over) {
            delay(16)
            ballX += vx; ballY += vy
            if (ballX < 0.04f || ballX > 0.96f) vx = -vx
            aiX += ((ballX - aiX) * 0.08f).coerceIn(-0.014f, 0.014f)

            if (vy > 0f && ballY in 0.86f..0.90f && abs(ballX - playerX) < 0.14f) {
                vy = -abs(vy) * 1.03f
                vx = ((ballX - playerX) / 0.14f) * 0.018f
                feedback.tap()
            }
            if (vy < 0f && ballY in 0.10f..0.14f && abs(ballX - aiX) < 0.14f) {
                vy = abs(vy) * 1.03f
                vx = ((ballX - aiX) / 0.14f) * 0.018f
                feedback.action()
            }
            if (ballY < 0.02f) {
                playerPts++; feedback.score()
                ballX = 0.5f; ballY = 0.5f; vx = 0.010f; vy = 0.012f
                if (playerPts >= 7) {
                    over = true; feedback.win(); onScoreUpdate(playerPts * 50)
                }
            } else if (ballY > 0.98f) {
                aiPts++; feedback.lose()
                ballX = 0.5f; ballY = 0.5f; vx = 0.010f; vy = -0.012f
                if (aiPts >= 7) {
                    over = true; onScoreUpdate(playerPts * 25)
                }
            }
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "بونج الكلاسيكي" else "Cyber Pong",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { reset() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(label = if (isArabic) "أنت" else "You", value = "$playerPts", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الحاسوب" else "CPU", value = "$aiPts", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الأفضل" else "Best", value = "$bestScore", modifier = Modifier.weight(1f))
        }

        if (over) {
            GameResultBanner(
                headline = if (playerPts >= 7) (if (isArabic) "فزت بالمباراة!" else "You Won!") else (if (isArabic) "فاز الحاسوب" else "CPU Won"),
                detail = "$playerPts - $aiPts",
                buttonLabel = if (isArabic) "مباراة جديدة" else "Rematch",
                onAction = { reset() }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        playerX = (change.position.x / size.width).coerceIn(0.12f, 0.88f)
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0A1120)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawLine(Color.White.copy(alpha = 0.2f), Offset(0f, h / 2f), Offset(w, h / 2f), 4f)
                drawRoundRect(ZunCoral, Offset(aiX * w - w * 0.12f, h * 0.10f), Size(w * 0.24f, 16f), CornerRadius(8f, 8f))
                drawRoundRect(ZunCyanBright, Offset(playerX * w - w * 0.12f, h * 0.88f), Size(w * 0.24f, 16f), CornerRadius(8f, 8f))
                drawCircle(ZunGold, radius = 14f, center = Offset(ballX * w, ballY * h))
            }
        }
    }
}

// 8. Asteroid Blaster (Space arcade shooter with twin lasers & wave splitting)
private data class SpaceRock(val x: Float, val y: Float, val vx: Float, val vy: Float, val radius: Float)
private data class SpaceLaser(val x: Float, val y: Float, val vx: Float, val vy: Float)

@Composable
fun AsteroidBlasterGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var shipX by remember { mutableFloatStateOf(0.5f) }
    var rocks by remember { mutableStateOf(listOf<SpaceRock>()) }
    var lasers by remember { mutableStateOf(listOf<SpaceLaser>()) }
    var score by remember { mutableIntStateOf(0) }
    var wave by remember { mutableIntStateOf(1) }
    var over by remember { mutableStateOf(false) }

    fun spawnWave(wNum: Int) {
        rocks = List(3 + wNum) {
            SpaceRock(
                x = Random.nextFloat() * 0.84f + 0.08f,
                y = Random.nextFloat() * 0.25f + 0.06f,
                vx = (Random.nextFloat() - 0.5f) * 0.014f,
                vy = Random.nextFloat() * 0.008f + 0.004f,
                radius = 0.055f
            )
        }
    }

    LaunchedEffect(Unit) { spawnWave(1) }

    LaunchedEffect(over) {
        var tick = 0
        while (!over) {
            delay(20)
            tick++
            val nextRocks = rocks.map { r ->
                var nx = r.x + r.vx
                var ny = r.y + r.vy
                var nvx = r.vx
                var nvy = r.vy
                if (nx < 0.05f || nx > 0.95f) {
                    nvx = -nvx; nx = nx.coerceIn(0.05f, 0.95f)
                }
                if (ny > 1.02f) ny = -0.02f
                r.copy(x = nx, y = ny, vx = nvx, vy = nvy)
            }.toMutableList()

            val nextLasers = lasers.mapNotNull { l ->
                val ny = l.y + l.vy
                if (ny < 0f) null else l.copy(y = ny)
            }.toMutableList()

            if (tick % 12 == 0) {
                nextLasers.add(SpaceLaser(shipX, 0.84f, 0f, -0.032f))
            }

            val lIter = nextLasers.iterator()
            while (lIter.hasNext()) {
                val l = lIter.next()
                val hitIdx = nextRocks.indexOfFirst { r -> hypot(l.x - r.x, l.y - r.y) < r.radius }
                if (hitIdx >= 0) {
                    val rock = nextRocks.removeAt(hitIdx)
                    lIter.remove()
                    score += 30
                    feedback.score()
                    if (rock.radius > 0.036f) {
                        nextRocks.add(rock.copy(vx = -0.009f, radius = 0.028f))
                        nextRocks.add(rock.copy(vx = 0.009f, radius = 0.028f))
                    }
                }
            }

            if (nextRocks.any { r -> hypot(shipX - r.x, 0.86f - r.y) < r.radius + 0.03f }) {
                over = true
                feedback.lose()
                onScoreUpdate(score)
            } else if (nextRocks.isEmpty()) {
                wave++
                onScoreUpdate(score)
                spawnWave(wave)
                lasers = emptyList()
                continue
            }

            rocks = nextRocks
            lasers = nextLasers
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "مدمر الكويكبات" else "Asteroid Blaster",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = {
            score = 0; wave = 1; over = false; lasers = emptyList(); spawnWave(1)
        }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(label = if (isArabic) "النقاط" else "Score", value = "$score", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الموجة" else "Wave", value = "$wave", modifier = Modifier.weight(1f))
            HudStatPill(label = if (isArabic) "الأفضل" else "Best", value = "$bestScore", modifier = Modifier.weight(1f))
        }

        if (over) {
            GameResultBanner(
                headline = if (isArabic) "تحطمت السفينة!" else "Ship Destroyed!",
                detail = if (isArabic) "النتيجة: $score (موجة $wave)" else "Score: $score (Wave $wave)",
                buttonLabel = if (isArabic) "انطلق مجددًا" else "Launch Again",
                onAction = { score = 0; wave = 1; over = false; lasers = emptyList(); spawnWave(1) }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        shipX = (change.position.x / size.width).coerceIn(0.08f, 0.92f)
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF050A14)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                lasers.forEach { l ->
                    drawLine(ZunCyanBright, Offset(l.x * w, l.y * h), Offset(l.x * w, l.y * h + 18f), 6f)
                }
                rocks.forEach { r ->
                    drawCircle(Color(0xFF475569), radius = r.radius * w, center = Offset(r.x * w, r.y * h))
                    drawCircle(ZunCoral, radius = r.radius * w, center = Offset(r.x * w, r.y * h), style = Stroke(3.5f))
                }
                val sx = shipX * w
                val sy = h * 0.86f
                val ship = Path().apply {
                    moveTo(sx, sy - 24f)
                    lineTo(sx - 20f, sy + 18f)
                    lineTo(sx + 20f, sy + 18f)
                    close()
                }
                drawPath(ship, color = ZunGold)
            }
        }
    }
}
