package com.zunvora.app.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mukeshsolanki.snake.SnakeBoardConfig
import com.mukeshsolanki.snake.SnakeDirection
import com.mukeshsolanki.snake.SnakeEngine
import com.mukeshsolanki.snake.SnakeGameState
import com.zunvora.app.R
import kotlinx.coroutines.delay
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnakeScreen(
    isArabic: Boolean,
    bestScore: Int,
    savedStateJson: String?,
    onSaveState: (stateJson: String, summary: String) -> Unit,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var gameState by remember {
        val restored = savedStateJson?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { Json.decodeFromString<SnakeGameState>(raw) }.getOrNull()
        }
        mutableStateOf(
            if (restored != null && !restored.isGameOver) restored else SnakeGameState()
        )
    }
    var pendingDir by remember { mutableStateOf(gameState.direction) }
    var isPaused by remember { mutableStateOf(false) }

    fun persistNow(cur: SnakeGameState) {
        val label = if (isArabic) "نقاط ${cur.score} • طول ${cur.snake.size}" else "Score ${cur.score} • Len ${cur.snake.size}"
        runCatching { onSaveState(Json.encodeToString(cur), label) }
    }

    LaunchedEffect(isPaused, gameState.isGameOver) {
        while (!isPaused && !gameState.isGameOver) {
            delay(175)
            gameState = SnakeEngine.step(gameState, pendingDir)
        }
    }

    LaunchedEffect(gameState.score, gameState.snake.size, gameState.isGameOver) {
        if (gameState.score > 0 || gameState.snake.size > 3) {
            persistNow(gameState)
        }
        if (gameState.score > 0) {
            onScoreUpdate(gameState.score)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (gameState.score > 0 || gameState.snake.size > 3) {
                persistNow(gameState)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isArabic) "الثعبان الكلاسيكي" else "Classic Snake") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("snake_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { if (!gameState.isGameOver) isPaused = !isPaused },
                        modifier = Modifier.testTag("snake_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = "Pause/Resume"
                        )
                    }
                    IconButton(
                        onClick = {
                            gameState = SnakeGameState()
                            pendingDir = SnakeDirection.RIGHT
                            isPaused = false
                            persistNow(gameState)
                        },
                        modifier = Modifier.testTag("snake_reset_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.cd_restart))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isArabic) "النقاط" else "SCORE", style = MaterialTheme.typography.labelSmall)
                        Text(gameState.score.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isArabic) "الأفضل" else "BEST", style = MaterialTheme.typography.labelSmall)
                        Text(maxOf(bestScore, gameState.score).toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (gameState.isGameOver) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(if (isArabic) "انتهت اللعبة!" else "Game Over!", fontWeight = FontWeight.Bold)
                        Button(onClick = {
                            gameState = SnakeGameState()
                            pendingDir = SnakeDirection.RIGHT
                            isPaused = false
                        }) {
                            Text(if (isArabic) "إعادة اللعب" else "Restart")
                        }
                    }
                }
            }

            var dragX by remember { mutableFloatStateOf(0f) }
            var dragY by remember { mutableFloatStateOf(0f) }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF071A15)),
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { dragX = 0f; dragY = 0f },
                                onDrag = { _, amt -> dragX += amt.x; dragY += amt.y },
                                onDragEnd = {
                                    if (abs(dragX) > abs(dragY) && abs(dragX) > 28f) {
                                        val req = if (dragX > 0) SnakeDirection.RIGHT else SnakeDirection.LEFT
                                        if (!gameState.direction.isOpposite(req)) pendingDir = req
                                    } else if (abs(dragY) > 28f) {
                                        val req = if (dragY > 0) SnakeDirection.DOWN else SnakeDirection.UP
                                        if (!gameState.direction.isOpposite(req)) pendingDir = req
                                    }
                                }
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        val cells = SnakeBoardConfig.BOARD_SIZE
                        val cellSize = size.width / cells
                        // Food
                        drawCircle(
                            color = Color(0xFFF43F5E),
                            radius = cellSize * 0.42f,
                            center = Offset(
                                (gameState.food.x + 0.5f) * cellSize,
                                (gameState.food.y + 0.5f) * cellSize
                            )
                        )
                        // Snake body & head
                        gameState.snake.forEachIndexed { idx, p ->
                            drawRoundRect(
                                color = if (idx == 0) Color(0xFF34D399) else Color(0xFF10B981),
                                topLeft = Offset(p.x * cellSize + 2f, p.y * cellSize + 2f),
                                size = Size(cellSize - 4f, cellSize - 4f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledTonalIconButton(
                        onClick = { if (!gameState.direction.isOpposite(SnakeDirection.UP)) pendingDir = SnakeDirection.UP },
                        modifier = Modifier.size(54.dp).testTag("snake_up_btn")
                    ) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Up")
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        FilledTonalIconButton(
                            onClick = { if (!gameState.direction.isOpposite(SnakeDirection.LEFT)) pendingDir = SnakeDirection.LEFT },
                            modifier = Modifier.size(54.dp).testTag("snake_left_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Left")
                        }
                        FilledTonalIconButton(
                            onClick = { if (!gameState.direction.isOpposite(SnakeDirection.DOWN)) pendingDir = SnakeDirection.DOWN },
                            modifier = Modifier.size(54.dp).testTag("snake_down_btn")
                        ) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Down")
                        }
                        FilledTonalIconButton(
                            onClick = { if (!gameState.direction.isOpposite(SnakeDirection.RIGHT)) pendingDir = SnakeDirection.RIGHT },
                            modifier = Modifier.size(54.dp).testTag("snake_right_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Right")
                        }
                    }
                }
            }

            Text(
                text = "Engine: mukeshsolanki/snake-game-android (MIT License)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
