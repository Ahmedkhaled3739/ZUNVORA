package com.zunvora.app.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.VerticalAlignBottom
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jetgame.tetris.logic.TetrisEngine
import com.jetgame.tetris.logic.TetrisState
import com.jetgame.tetris.logic.TetrisStatus
import com.zunvora.app.R
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunGold
import kotlinx.coroutines.delay
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TetrisScreen(
    isArabic: Boolean,
    bestScore: Int,
    savedStateJson: String?,
    onSaveState: (stateJson: String, summary: String) -> Unit,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var state by remember {
        val restored = savedStateJson?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { Json.decodeFromString<TetrisState>(raw) }.getOrNull()
        }
        mutableStateOf(
            if (restored != null && restored.status != TetrisStatus.GAME_OVER) {
                restored.copy(status = TetrisStatus.RUNNING)
            } else {
                TetrisEngine.newGame()
            }
        )
    }

    fun persistNow(cur: TetrisState) {
        val label = if (isArabic) "نقاط ${cur.score} • ${cur.lines} سطر" else "Score ${cur.score} • ${cur.lines} lines"
        runCatching { onSaveState(Json.encodeToString(cur), label) }
    }

    LaunchedEffect(state.status, state.level) {
        while (state.status == TetrisStatus.RUNNING) {
            delay(state.tickDelayMs)
            state = TetrisEngine.tick(state)
        }
    }

    LaunchedEffect(state.score, state.lines, state.status) {
        if (state.score > 0 || state.bricks.isNotEmpty()) {
            persistNow(state)
        }
        if (state.score > 0) {
            onScoreUpdate(state.score)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val paused = if (state.status == TetrisStatus.RUNNING) state.copy(status = TetrisStatus.PAUSED) else state
            if (paused.score > 0 || paused.bricks.isNotEmpty()) {
                persistNow(paused)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isArabic) "تتريس الكلاسيكية" else "Block Drop (Tetris)") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tetris_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            state = when (state.status) {
                                TetrisStatus.RUNNING -> state.copy(status = TetrisStatus.PAUSED)
                                TetrisStatus.PAUSED -> state.copy(status = TetrisStatus.RUNNING)
                                TetrisStatus.GAME_OVER -> state
                            }
                        },
                        modifier = Modifier.testTag("tetris_pause_button")
                    ) {
                        Icon(
                            imageVector = if (state.status == TetrisStatus.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = "Pause/Resume"
                        )
                    }
                    IconButton(
                        onClick = {
                            state = TetrisEngine.newGame()
                            persistNow(state)
                        },
                        modifier = Modifier.testTag("tetris_reset_button")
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
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TetrisStatBox(if (isArabic) "النقاط" else "SCORE", state.score.toString(), Modifier.weight(1f))
                TetrisStatBox(if (isArabic) "الأفضل" else "BEST", maxOf(bestScore, state.score).toString(), Modifier.weight(1f))
                TetrisStatBox(if (isArabic) "الأسطر" else "LINES", "${state.lines} (L${state.level})", Modifier.weight(1f))
            }

            if (state.status == TetrisStatus.GAME_OVER) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isArabic) "انتهت الجولة!" else "Game Over!",
                            fontWeight = FontWeight.Bold
                        )
                        Button(onClick = { state = TetrisEngine.newGame() }) {
                            Text(if (isArabic) "لعب مجددًا" else "Play Again")
                        }
                    }
                }
            } else if (state.status == TetrisStatus.PAUSED) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = if (isArabic) "متوقف مؤقتًا" else "Paused",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 420.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1020)),
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(0.5f)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                            val cellW = size.width / state.cols
                            val cellH = size.height / state.rows

                            // Subtle grid
                            for (c in 0..state.cols) {
                                drawLine(
                                    color = Color(0xFF1E293B),
                                    start = Offset(c * cellW, 0f),
                                    end = Offset(c * cellW, size.height),
                                    strokeWidth = 1f
                                )
                            }
                            for (r in 0..state.rows) {
                                drawLine(
                                    color = Color(0xFF1E293B),
                                    start = Offset(0f, r * cellH),
                                    end = Offset(size.width, r * cellH),
                                    strokeWidth = 1f
                                )
                            }

                            // Locked bricks
                            state.bricks.forEach { pos ->
                                if (pos.x in 0 until state.cols && pos.y in 0 until state.rows) {
                                    drawRect(
                                        color = ZunCyanBright,
                                        topLeft = Offset(pos.x * cellW + 1.5f, pos.y * cellH + 1.5f),
                                        size = Size(cellW - 3f, cellH - 3f)
                                    )
                                }
                            }

                            // Active piece
                            state.spirit.location.forEach { pos ->
                                if (pos.x in 0 until state.cols && pos.y in 0 until state.rows) {
                                    drawRect(
                                        color = ZunGold,
                                        topLeft = Offset(pos.x * cellW + 1.5f, pos.y * cellH + 1.5f),
                                        size = Size(cellW - 3f, cellH - 3f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    // Next Piece Preview
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isArabic) "التالي" else "NEXT",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0A1020))
                                .padding(8.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val locs = state.spiritNext.shape
                                if (locs.isNotEmpty()) {
                                    val minX = locs.minOf { it.x }
                                    val minY = locs.minOf { it.y }
                                    val step = size.minDimension / 4f
                                    locs.forEach { p ->
                                        drawRect(
                                            color = ZunGold,
                                            topLeft = Offset((p.x - minX) * step + 2f, (p.y - minY) * step + 2f),
                                            size = Size(step - 4f, step - 4f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Controls
                Row(
                    modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = { state = TetrisEngine.move(state, -1, 0) },
                        modifier = Modifier.size(54.dp).testTag("tetris_left_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Left")
                    }
                    FilledTonalIconButton(
                        onClick = { state = TetrisEngine.tick(state) },
                        modifier = Modifier.size(54.dp).testTag("tetris_down_btn")
                    ) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Down")
                    }
                    FilledTonalIconButton(
                        onClick = { state = TetrisEngine.rotate(state) },
                        modifier = Modifier.size(54.dp).testTag("tetris_rotate_btn")
                    ) {
                        Icon(Icons.Filled.RotateRight, contentDescription = "Rotate")
                    }
                    FilledTonalIconButton(
                        onClick = { state = TetrisEngine.hardDrop(state) },
                        modifier = Modifier.size(54.dp).testTag("tetris_drop_btn")
                    ) {
                        Icon(Icons.Filled.VerticalAlignBottom, contentDescription = "Drop")
                    }
                    FilledTonalIconButton(
                        onClick = { state = TetrisEngine.move(state, 1, 0) },
                        modifier = Modifier.size(54.dp).testTag("tetris_right_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Right")
                    }
                }
            }

            Text(
                text = "Engine: vitaviva/compose-tetris (MIT License)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun TetrisStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = modifier) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
