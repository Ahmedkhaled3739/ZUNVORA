package com.zunvora.app.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

// 1. Turbo Drift Rally (Top-Down Oval Drift Track + Checkpoints + Nitro)
@Composable
fun TurboDriftCarsGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var carX by remember { mutableFloatStateOf(0.5f) }
    var carY by remember { mutableFloatStateOf(0.84f) }
    var heading by remember { mutableFloatStateOf(0f) } // radians, 0 = right
    var speed by remember { mutableFloatStateOf(0.18f) }
    var steerDir by remember { mutableIntStateOf(0) } // -1 left, 0 straight, 1 right
    var nitroActive by remember { mutableStateOf(false) }
    var nitroFuel by remember { mutableFloatStateOf(1f) }
    var nextGate by remember { mutableIntStateOf(0) }
    var laps by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var skidMarks by remember { mutableStateOf(listOf<Pair<Float, Float>>()) }

    val gates = remember {
        listOf(
            0.84f to 0.50f, // East
            0.50f to 0.16f, // North
            0.16f to 0.50f, // West
            0.50f to 0.84f  // South start/finish
        )
    }

    fun reset() {
        carX = 0.50f; carY = 0.84f; heading = 0f; speed = 0.22f
        steerDir = 0; nitroActive = false; nitroFuel = 1f
        nextGate = 0; laps = 0; elapsedSec = 0f; skidMarks = emptyList()
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16)
            val dt = 0.016f
            elapsedSec += dt
            heading += steerDir * 3.1f * dt
            val boost = if (nitroActive && nitroFuel > 0f) {
                nitroFuel = (nitroFuel - dt * 0.45f).coerceAtLeast(0f)
                1.55f
            } else {
                nitroFuel = (nitroFuel + dt * 0.12f).coerceAtMost(1f)
                1.0f
            }
            // Check off-track friction (elliptical ring between inner r=0.19 and outer r=0.44)
            val dx = (carX - 0.5f) / 0.42f
            val dy = (carY - 0.5f) / 0.42f
            val distNorm = hypot(dx, dy)
            val onTrack = distNorm in 0.44f..1.02f
            val targetSpeed = (if (onTrack) 0.28f else 0.14f) * boost
            speed += (targetSpeed - speed) * 0.12f

            carX = (carX + cos(heading) * speed * dt).coerceIn(0.06f, 0.94f)
            carY = (carY + sin(heading) * speed * dt).coerceIn(0.06f, 0.94f)

            if (steerDir != 0 && onTrack) {
                skidMarks = (skidMarks + (carX to carY)).takeLast(45)
            }

            val gx = gates[nextGate].first
            val gy = gates[nextGate].second
            if (hypot(carX - gx, carY - gy) < 0.14f) {
                if (nextGate == 3) {
                    laps++
                    feedback.win()
                    onScoreUpdate(laps * 250 + (nitroFuel * 100).toInt())
                } else {
                    feedback.score()
                }
                nextGate = (nextGate + 1) % gates.size
            }
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "سباق الانجراف" else "Turbo Drift Rally",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { reset() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "اللفات" else "Laps",
                value = "$laps",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "النيترو" else "Nitro",
                value = "${(nitroFuel * 100).toInt()}%",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0A141E),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val outerPad = 0.08f
                val innerPad = 0.30f
                // Outer track asphalt
                drawOval(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * outerPad, h * outerPad),
                    size = Size(w * (1f - 2 * outerPad), h * (1f - 2 * outerPad))
                )
                drawOval(
                    color = ZunCyanBright.copy(alpha = 0.7f),
                    topLeft = Offset(w * outerPad, h * outerPad),
                    size = Size(w * (1f - 2 * outerPad), h * (1f - 2 * outerPad)),
                    style = Stroke(5f)
                )
                // Inner island
                drawOval(
                    color = Color(0xFF064E3B),
                    topLeft = Offset(w * innerPad, h * innerPad),
                    size = Size(w * (1f - 2 * innerPad), h * (1f - 2 * innerPad))
                )
                drawOval(
                    color = ZunGold.copy(alpha = 0.7f),
                    topLeft = Offset(w * innerPad, h * innerPad),
                    size = Size(w * (1f - 2 * innerPad), h * (1f - 2 * innerPad)),
                    style = Stroke(4f)
                )
                // Active checkpoint
                val g = gates[nextGate]
                drawCircle(
                    color = if (nextGate == 3) ZunEmerald.copy(alpha = 0.45f) else ZunGold.copy(alpha = 0.45f),
                    radius = w * 0.075f,
                    center = Offset(g.first * w, g.second * h)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.075f,
                    center = Offset(g.first * w, g.second * h),
                    style = Stroke(3f)
                )
                // Drift skid trail
                skidMarks.forEach { (sx, sy) ->
                    drawCircle(Color.Black.copy(alpha = 0.35f), radius = 4f, center = Offset(sx * w, sy * h))
                }
                // Car
                val cx = carX * w
                val cy = carY * h
                rotate(degrees = (heading * 180f / PI.toFloat()), pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = if (nitroActive && nitroFuel > 0f) ZunGold else ZunCoral,
                        topLeft = Offset(cx - 22f, cy - 12f),
                        size = Size(44f, 24f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = ZunCyanBright,
                        topLeft = Offset(cx + 2f, cy - 8f),
                        size = Size(12f, 16f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { steerDir = if (steerDir == -1) 0 else -1; feedback.tap() },
                modifier = Modifier.weight(1f).height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (steerDir == -1) ZunCyanBright else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (steerDir == -1) Color.Black else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(if (isArabic) "◀ يسار" else "◀ LEFT", fontWeight = FontWeight.Black)
            }
            Button(
                onClick = { nitroActive = !nitroActive; feedback.action() },
                modifier = Modifier.weight(1f).height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (nitroActive) ZunGold else ZunEmerald
                )
            ) {
                Text(if (isArabic) "🔥 تيربو" else "🔥 NITRO", fontWeight = FontWeight.Black)
            }
            Button(
                onClick = { steerDir = if (steerDir == 1) 0 else 1; feedback.tap() },
                modifier = Modifier.weight(1f).height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (steerDir == 1) ZunCyanBright else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (steerDir == 1) Color.Black else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(if (isArabic) "يمين ▶" else "RIGHT ▶", fontWeight = FontWeight.Black)
            }
        }
    }
}

// 2. Neon Grand Prix (4-Lane Speed Racer + Fuel & Nitro)
private data class RivalCar(val lane: Int, val y: Float, val colorIdx: Int, val isPickup: Boolean = false)

@Composable
fun NeonGpRacingGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var playerLane by remember { mutableIntStateOf(1) }
    var rivals by remember { mutableStateOf(listOf<RivalCar>()) }
    var distance by remember { mutableIntStateOf(0) }
    var fuel by remember { mutableFloatStateOf(1f) }
    var scrollOffset by remember { mutableFloatStateOf(0f) }
    var crashed by remember { mutableStateOf(false) }

    fun reset() {
        playerLane = 1
        rivals = emptyList()
        distance = 0
        fuel = 1f
        scrollOffset = 0f
        crashed = false
    }

    LaunchedEffect(crashed) {
        var tick = 0
        while (!crashed) {
            delay(25)
            tick++
            val speed = 0.014f + (distance / 1500f).coerceAtMost(0.015f)
            scrollOffset = (scrollOffset + speed * 800f) % 80f
            fuel = (fuel - 0.0018f).coerceAtLeast(0f)
            if (tick % 4 == 0) distance += 5

            val moved = rivals.mapNotNull { r ->
                val ny = r.y + speed
                if (ny > 1.1f) null else r.copy(y = ny)
            }.toMutableList()

            if (tick % 20 == 0) {
                val lane = Random.nextInt(4)
                val isPickup = tick % 80 == 0
                moved.add(RivalCar(lane = lane, y = -0.1f, colorIdx = Random.nextInt(3), isPickup = isPickup))
            }

            // Collision check at player Y ~ 0.80f
            val hitIter = moved.iterator()
            while (hitIter.hasNext()) {
                val r = hitIter.next()
                if (r.lane == playerLane && abs(r.y - 0.80f) < 0.09f) {
                    if (r.isPickup) {
                        fuel = (fuel + 0.35f).coerceAtMost(1f)
                        distance += 40
                        feedback.score()
                        hitIter.remove()
                    } else {
                        crashed = true
                        feedback.lose()
                        onScoreUpdate(distance)
                        break
                    }
                }
            }
            if (!crashed && fuel <= 0f) {
                crashed = true
                feedback.lose()
                onScoreUpdate(distance)
            }
            rivals = moved
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "الجائزة الكبرى" else "Neon Grand Prix",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { reset() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "المسافة" else "Dist",
                value = "${distance}m",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الوقود" else "Fuel",
                value = "${(fuel * 100).toInt()}%",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (crashed) {
            GameResultBanner(
                headline = if (fuel <= 0f) (if (isArabic) "نفد الوقود!" else "Out of Fuel!") else (if (isArabic) "حادث على المضمار!" else "Crash!"),
                detail = if (isArabic) "قطعت مسافة $distance متر" else "Covered $distance m",
                buttonLabel = if (isArabic) "سباق جديد" else "Race Again",
                onAction = { reset() }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(crashed) {
                    detectTapGestures { offset ->
                        if (crashed) return@detectTapGestures
                        val lane = ((offset.x / size.width) * 4).toInt().coerceIn(0, 3)
                        if (lane != playerLane) {
                            playerLane = lane
                            feedback.tap()
                        }
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0A1120),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val laneW = size.width / 4f
                for (l in 1..3) {
                    var y = scrollOffset - 80f
                    while (y < size.height) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.28f),
                            start = Offset(l * laneW, y),
                            end = Offset(l * laneW, y + 40f),
                            strokeWidth = 4f
                        )
                        y += 80f
                    }
                }
                val carPalette = listOf(ZunCoral, ZunGold, Color(0xFFA855F7))
                rivals.forEach { r ->
                    val cx = (r.lane + 0.5f) * laneW
                    val cy = r.y * size.height
                    if (r.isPickup) {
                        drawCircle(ZunEmerald, radius = 22f, center = Offset(cx, cy))
                        drawCircle(Color.White, radius = 10f, center = Offset(cx, cy))
                    } else {
                        drawRoundRect(
                            color = carPalette[r.colorIdx],
                            topLeft = Offset(cx - laneW * 0.25f, cy - 36f),
                            size = Size(laneW * 0.5f, 72f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
                val px = (playerLane + 0.5f) * laneW
                val py = size.height * 0.80f
                drawRoundRect(
                    color = ZunCyanBright,
                    topLeft = Offset(px - laneW * 0.26f, py - 38f),
                    size = Size(laneW * 0.52f, 76f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(px - laneW * 0.16f, py - 18f),
                    size = Size(laneW * 0.32f, 22f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
    }
}

// 3. Hill Climb Buggy (2D Terrain Physics, Gas/Brake, Fuel & Coins)
@Composable
fun HillClimbBuggyGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var worldX by remember { mutableFloatStateOf(0f) }
    var velX by remember { mutableFloatStateOf(0f) }
    var carAngle by remember { mutableFloatStateOf(0f) }
    var fuel by remember { mutableFloatStateOf(1f) }
    var coins by remember { mutableIntStateOf(0) }
    var gasPressed by remember { mutableStateOf(false) }
    var brakePressed by remember { mutableStateOf(false) }
    var ended by remember { mutableStateOf(false) }
    var lastPickupX by remember { mutableIntStateOf(0) }

    fun terrainHeight(x: Float): Float =
        0.65f + 0.12f * sin(x * 0.9f) + 0.06f * sin(x * 2.1f)

    fun terrainSlope(x: Float): Float =
        0.12f * 0.9f * cos(x * 0.9f) + 0.06f * 2.1f * cos(x * 2.1f)

    fun reset() {
        worldX = 0f; velX = 0f; carAngle = 0f; fuel = 1f; coins = 0
        gasPressed = false; brakePressed = false; ended = false; lastPickupX = 0
    }

    LaunchedEffect(ended) {
        while (!ended) {
            delay(20)
            val slope = terrainSlope(worldX)
            val accel = when {
                gasPressed -> 0.085f
                brakePressed -> -0.075f
                else -> -0.015f
            }
            velX = (velX + (accel - slope * 0.055f) * 0.18f).coerceIn(-0.08f, 0.24f)
            worldX += velX * 0.35f
            if (worldX < 0f) {
                worldX = 0f; velX = 0f
            }
            carAngle = atan2(slope, 1f)
            fuel = (fuel - (if (gasPressed) 0.0022f else 0.0008f)).coerceAtLeast(0f)

            val bucket = (worldX / 4f).toInt()
            if (bucket > lastPickupX) {
                lastPickupX = bucket
                if (bucket % 3 == 0) {
                    fuel = (fuel + 0.35f).coerceAtMost(1f)
                    feedback.win()
                } else {
                    coins += 10
                    feedback.score()
                }
            }
            if (fuel <= 0f) {
                ended = true
                feedback.lose()
                onScoreUpdate((worldX * 15).toInt() + coins)
            }
        }
    }

    val totalScore = (worldX * 15).toInt() + coins

    ZunvoraGameScaffold(
        title = if (isArabic) "تسلق التلال" else "Hill Climb Buggy",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { reset() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "النقاط" else "Score",
                value = "$totalScore",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الوقود" else "Fuel",
                value = "${(fuel * 100).toInt()}%",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (ended) {
            GameResultBanner(
                headline = if (isArabic) "توقفت المركبة!" else "Out of Fuel!",
                detail = if (isArabic) "النتيجة النهائية: $totalScore" else "Final Score: $totalScore",
                buttonLabel = if (isArabic) "قُد مجددًا" else "Drive Again",
                onAction = { reset() }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0A1120)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(0f, h)
                    var px = 0f
                    while (px <= w) {
                        val wx = worldX - 1.5f + (px / w) * 6f
                        lineTo(px, terrainHeight(wx) * h)
                        px += 12f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(path, color = Color(0xFF1E3A2F))
                drawPath(path, color = ZunEmerald, style = Stroke(5f))

                // Upcoming fuel/coin markers
                for (b in (lastPickupX + 1)..(lastPickupX + 2)) {
                    val mx = b * 4f
                    val screenX = ((mx - (worldX - 1.5f)) / 6f) * w
                    if (screenX in 0f..w) {
                        val sy = terrainHeight(mx) * h - 34f
                        drawCircle(if (b % 3 == 0) ZunCoral else ZunGold, radius = 16f, center = Offset(screenX, sy))
                    }
                }

                // Player buggy
                val bx = w * 0.25f
                val by = terrainHeight(worldX) * h - 22f
                rotate(degrees = carAngle * 180f / PI.toFloat(), pivot = Offset(bx, by)) {
                    drawRoundRect(
                        color = ZunCoral,
                        topLeft = Offset(bx - 36f, by - 22f),
                        size = Size(72f, 24f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawCircle(Color.White, radius = 12f, center = Offset(bx - 20f, by + 6f))
                    drawCircle(Color.White, radius = 12f, center = Offset(bx + 20f, by + 6f))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { brakePressed = !brakePressed; if (brakePressed) gasPressed = false; feedback.tap() },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (brakePressed) ZunCoral else Color(0xFF334155))
            ) {
                Text(if (isArabic) "فرامل" else "BRAKE", fontWeight = FontWeight.Black)
            }
            Button(
                onClick = { gasPressed = !gasPressed; if (gasPressed) brakePressed = false; feedback.action() },
                modifier = Modifier.weight(1.4f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (gasPressed) ZunEmerald else ZunCyanBright)
            ) {
                Text(if (isArabic) "بنزين ⚡" else "GAS ⚡", fontWeight = FontWeight.Black)
            }
        }
    }
}

// 4. Sky Flap Dash (Tap-to-fly gravity glider)
private data class SkyPipe(val x: Float, val gapY: Float, val passed: Boolean = false)

@Composable
fun SkyFlapDashGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var birdY by remember { mutableFloatStateOf(0.5f) }
    var birdVel by remember { mutableFloatStateOf(0f) }
    var pipes by remember { mutableStateOf(listOf(SkyPipe(0.95f, 0.45f), SkyPipe(1.45f, 0.58f))) }
    var score by remember { mutableIntStateOf(0) }
    var started by remember { mutableStateOf(false) }
    var crashed by remember { mutableStateOf(false) }

    fun reset() {
        birdY = 0.5f; birdVel = 0f
        pipes = listOf(SkyPipe(0.95f, 0.45f), SkyPipe(1.45f, 0.58f))
        score = 0; started = false; crashed = false
    }

    LaunchedEffect(started, crashed) {
        if (!started || crashed) return@LaunchedEffect
        while (!crashed) {
            delay(18)
            birdVel += 0.0014f
            birdY += birdVel
            val gapHalf = 0.14f
            var nextScore = score
            val updated = pipes.map { p ->
                val nx = p.x - 0.0085f
                if (nx < -0.1f) {
                    SkyPipe(1.1f, Random.nextFloat() * 0.45f + 0.27f, false)
                } else {
                    val passedNow = if (!p.passed && nx < 0.25f) {
                        nextScore++
                        feedback.score()
                        true
                    } else p.passed
                    p.copy(x = nx, passed = passedNow)
                }
            }
            pipes = updated
            score = nextScore

            val hitCeilingOrFloor = birdY < 0.04f || birdY > 0.96f
            val hitPipe = updated.any { p ->
                abs(p.x - 0.25f) < 0.06f && abs(birdY - p.gapY) > gapHalf
            }
            if (hitCeilingOrFloor || hitPipe) {
                crashed = true
                feedback.lose()
                onScoreUpdate(score)
            }
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "تحليق السماء" else "Sky Flap Dash",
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
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (crashed) {
            GameResultBanner(
                headline = if (isArabic) "سقوط!" else "Crashed!",
                detail = if (isArabic) "تجاوزت $score حاجزًا" else "Passed $score gates",
                buttonLabel = if (isArabic) "حلق مجددًا" else "Fly Again",
                onAction = { reset() }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(crashed) {
                    detectTapGestures {
                        if (crashed) return@detectTapGestures
                        if (!started) started = true
                        birdVel = -0.022f
                        feedback.tap()
                    }
                },
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF071327),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val pipeW = w * 0.11f
                    val gapH = h * 0.28f
                    pipes.forEach { p ->
                        val px = p.x * w - pipeW / 2f
                        val topH = (p.gapY * h - gapH / 2f).coerceAtLeast(0f)
                        val botY = (p.gapY * h + gapH / 2f).coerceAtMost(h)
                        drawRoundRect(ZunEmerald, Offset(px, 0f), Size(pipeW, topH), CornerRadius(10f, 10f))
                        drawRoundRect(ZunEmerald, Offset(px, botY), Size(pipeW, h - botY), CornerRadius(10f, 10f))
                    }
                    val bx = w * 0.25f
                    val by = birdY * h
                    drawCircle(ZunGold, radius = 22f, center = Offset(bx, by))
                    drawCircle(Color.White, radius = 7f, center = Offset(bx + 8f, by - 6f))
                }
                if (!started && !crashed) {
                    Text(
                        text = if (isArabic) "انقر للتحليق" else "Tap to Fly",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

// 5. Dungeon Quest (9x9 Grid Adventure: Keys, Locked Doors, Treasures, Slimes & Exit Stairs)
@Composable
fun DungeonQuestGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val n = 9
    var floor by remember { mutableIntStateOf(1) }
    var player by remember { mutableStateOf(0 to 0) }
    var exit by remember { mutableStateOf(8 to 8) }
    var keysHeld by remember { mutableIntStateOf(0) }
    var hp by remember { mutableIntStateOf(3) }
    var gold by remember { mutableIntStateOf(0) }
    var walls by remember { mutableStateOf(emptySet<Pair<Int, Int>>()) }
    var keyTiles by remember { mutableStateOf(emptySet<Pair<Int, Int>>()) }
    var doors by remember { mutableStateOf(emptySet<Pair<Int, Int>>()) }
    var chests by remember { mutableStateOf(emptySet<Pair<Int, Int>>()) }
    var slimes by remember { mutableStateOf(emptyList<Pair<Int, Int>>()) }
    var status by remember { mutableIntStateOf(0) } // 0=playing, 1=dead

    fun buildFloor(f: Int) {
        val w = setOf(
            1 to 1, 1 to 2, 1 to 3, 2 to 5, 3 to 5, 3 to 6, 4 to 2, 5 to 2, 6 to 2,
            6 to 5, 6 to 6, 7 to 4, 2 to 7, 5 to 7, 7 to 7
        ).filter { it != (0 to 0) && it != (8 to 8) }.toSet()
        floor = f
        player = 0 to 0
        exit = 8 to 8
        walls = w
        keyTiles = setOf(0 to 6, 7 to 1)
        doors = setOf(7 to 8, 8 to 7)
        chests = setOf(2 to 2, 5 to 4, 4 to 7)
        slimes = listOf(2 to 4, 4 to 5, 6 to 3)
        keysHeld = 0
        status = 0
    }

    LaunchedEffect(Unit) { buildFloor(1) }

    fun moveHero(dr: Int, dc: Int) {
        if (status != 0) return
        val nr = player.first + dr
        val nc = player.second + dc
        if (nr !in 0 until n || nc !in 0 until n) return
        val next = nr to nc
        if (next in walls) return
        if (next in doors) {
            if (keysHeld > 0) {
                keysHeld--
                doors = doors - next
                feedback.action()
            } else {
                feedback.lose()
                return
            }
        }
        player = next
        if (next in keyTiles) {
            keyTiles = keyTiles - next
            keysHeld++
            feedback.score()
        }
        if (next in chests) {
            chests = chests - next
            gold += 50 * floor
            feedback.score()
        }
        // Patrol slimes
        val movedSlimes = slimes.map { s ->
            val opts = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1).mapNotNull { (sr, sc) ->
                val p = (s.first + sr) to (s.second + sc)
                if (p.first in 0 until n && p.second in 0 until n && p !in walls && p !in doors && p != exit) p else null
            }
            opts.randomOrNull() ?: s
        }
        slimes = movedSlimes
        if (next in movedSlimes) {
            hp--
            feedback.lose()
            if (hp <= 0) {
                status = 1
                onScoreUpdate(gold + floor * 100)
                return
            }
        }
        if (next == exit) {
            gold += 150 * floor
            feedback.win()
            onScoreUpdate(gold)
            buildFloor(floor + 1)
        } else {
            feedback.tap()
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "مغامرة الزنزانة" else "Dungeon Quest",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = {
            hp = 3; gold = 0
            buildFloor(1)
        }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "الطابق" else "Floor",
                value = "$floor",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الصحة" else "HP",
                value = "❤️$hp 🔑$keysHeld",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الذهب" else "Gold",
                value = "$gold",
                modifier = Modifier.weight(1f)
            )
        }

        if (status == 1) {
            GameResultBanner(
                headline = if (isArabic) "سقط المغامر!" else "Quest Ended!",
                detail = if (isArabic) "الطابق $floor • الذهب $gold" else "Floor $floor • Gold $gold",
                buttonLabel = if (isArabic) "ابدأ مجددًا" else "New Quest",
                onAction = { hp = 3; gold = 0; buildFloor(1) }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0A1120)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (r in 0 until n) {
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (c in 0 until n) {
                            val cell = r to c
                            val glyph = when {
                                cell == player -> "🧙"
                                cell == exit -> "🚪"
                                cell in slimes -> "👾"
                                cell in doors -> "🔒"
                                cell in keyTiles -> "🔑"
                                cell in chests -> "💎"
                                cell in walls -> ""
                                else -> ""
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (cell in walls) Color(0xFF334155) else Color(0xFF151E32)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (glyph.isNotEmpty()) Text(glyph, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { moveHero(0, -1) }, modifier = Modifier.weight(1f)) { Text("◀") }
            Button(onClick = { moveHero(-1, 0) }, modifier = Modifier.weight(1f)) { Text("▲") }
            Button(onClick = { moveHero(1, 0) }, modifier = Modifier.weight(1f)) { Text("▼") }
            Button(onClick = { moveHero(0, 1) }, modifier = Modifier.weight(1f)) { Text("▶") }
        }
    }
}

// 6. Temple Relic Run (3-Lane Endless Runner with Jump & Golden Relics)
private data class TempleObj(val lane: Int, val y: Float, val isRelic: Boolean)

@Composable
fun TempleRelicRunGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var lane by remember { mutableIntStateOf(1) }
    var jumpTime by remember { mutableFloatStateOf(0f) }
    var objs by remember { mutableStateOf(listOf<TempleObj>()) }
    var score by remember { mutableIntStateOf(0) }
    var dead by remember { mutableStateOf(false) }

    fun reset() {
        lane = 1; jumpTime = 0f; objs = emptyList(); score = 0; dead = false
    }

    LaunchedEffect(dead) {
        var tick = 0
        while (!dead) {
            delay(24)
            tick++
            if (jumpTime > 0f) jumpTime = (jumpTime - 0.024f).coerceAtLeast(0f)
            if (tick % 6 == 0) score += 2
            val spd = 0.015f + (score / 2500f).coerceAtMost(0.014f)
            val next = objs.mapNotNull { o ->
                val ny = o.y + spd
                if (ny > 1.05f) null else o.copy(y = ny)
            }.toMutableList()
            if (tick % 22 == 0) {
                next.add(TempleObj(Random.nextInt(3), -0.05f, isRelic = tick % 44 == 0))
            }
            val iter = next.iterator()
            while (iter.hasNext()) {
                val o = iter.next()
                if (o.lane == lane && abs(o.y - 0.82f) < 0.08f) {
                    if (o.isRelic) {
                        score += 50
                        feedback.score()
                        iter.remove()
                    } else if (jumpTime <= 0f) {
                        dead = true
                        feedback.lose()
                        onScoreUpdate(score)
                        break
                    }
                }
            }
            objs = next
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "هروب المعبد" else "Temple Relic Run",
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
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (dead) {
            GameResultBanner(
                headline = if (isArabic) "اصطدمت بفخ المعبد!" else "Hit a Temple Trap!",
                detail = if (isArabic) "مجموع النقاط: $score" else "Score: $score",
                buttonLabel = if (isArabic) "اهرب مجددًا" else "Run Again",
                onAction = { reset() }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(dead) {
                    detectTapGestures { offset ->
                        if (dead) return@detectTapGestures
                        if (offset.y < size.height * 0.45f) {
                            if (jumpTime <= 0f) {
                                jumpTime = 0.55f
                                feedback.action()
                            }
                        } else {
                            lane = ((offset.x / size.width) * 3).toInt().coerceIn(0, 2)
                            feedback.tap()
                        }
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1A1412)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val laneW = size.width / 3f
                drawLine(Color(0xFF78350F), Offset(laneW, 0f), Offset(laneW, size.height), 3f)
                drawLine(Color(0xFF78350F), Offset(laneW * 2, 0f), Offset(laneW * 2, size.height), 3f)

                objs.forEach { o ->
                    val cx = (o.lane + 0.5f) * laneW
                    val cy = o.y * size.height
                    if (o.isRelic) {
                        drawCircle(ZunGold, radius = 20f, center = Offset(cx, cy))
                    } else {
                        drawRoundRect(
                            ZunCoral,
                            topLeft = Offset(cx - laneW * 0.3f, cy - 16f),
                            size = Size(laneW * 0.6f, 32f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                    }
                }
                val px = (lane + 0.5f) * laneW
                val py = size.height * 0.82f
                val r = if (jumpTime > 0f) 30f else 22f
                drawCircle(if (jumpTime > 0f) ZunGold else ZunCyanBright, radius = r, center = Offset(px, py))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { lane = (lane - 1).coerceAtLeast(0); feedback.tap() }, modifier = Modifier.weight(1f)) {
                Text(if (isArabic) "◀ يسار" else "◀ Left")
            }
            Button(
                onClick = { if (jumpTime <= 0f) { jumpTime = 0.55f; feedback.action() } },
                modifier = Modifier.weight(1.2f),
                colors = ButtonDefaults.buttonColors(containerColor = ZunGold)
            ) {
                Text(if (isArabic) "قفز ▲" else "JUMP ▲", color = Color.Black, fontWeight = FontWeight.Black)
            }
            Button(onClick = { lane = (lane + 1).coerceAtMost(2); feedback.tap() }, modifier = Modifier.weight(1f)) {
                Text(if (isArabic) "يمين ▶" else "Right ▶")
            }
        }
    }
}
