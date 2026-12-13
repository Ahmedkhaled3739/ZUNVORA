package com.zunvora.app.ui.screens.games

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.DisposableEffect
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.vlibrovs.twentyfortyeight.domain.game.Board2048UiState
import com.vlibrovs.twentyfortyeight.domain.game.TwentyFortyEightEngine
import com.vlibrovs.twentyfortyeight.domain.game.model.Direction
import com.zunvora.app.R
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Game2048Screen(
    isArabic: Boolean,
    bestScore: Int,
    savedStateJson: String?,
    onSaveState: (stateJson: String, summary: String) -> Unit,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val engine = remember {
        TwentyFortyEightEngine().apply {
            if (!savedStateJson.isNullOrBlank()) {
                runCatching {
                    val decoded = Json.decodeFromString<Board2048UiState>(savedStateJson)
                    restore(decoded)
                }
            }
        }
    }
    var boardState by remember { mutableStateOf(engine.snapshot()) }

    fun persistNow(state: Board2048UiState) {
        val label = if (isArabic) "نقاط ${state.score} • ${state.moves} حركة" else "Score ${state.score} • ${state.moves} moves"
        runCatching { onSaveState(Json.encodeToString(state), label) }
    }

    LaunchedEffect(boardState) {
        if (boardState.moves > 0 || boardState.score > 0) {
            persistNow(boardState)
        }
        if (boardState.score > 0) {
            onScoreUpdate(boardState.score)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (boardState.moves > 0 || boardState.score > 0) {
                persistNow(boardState)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isArabic) "2048 الكلاسيكية" else "2048 Classic") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("game2048_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            boardState = engine.reset()
                            persistNow(boardState)
                        },
                        modifier = Modifier.testTag("game2048_reset_button")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScoreChip(
                    label = if (isArabic) "النقاط" else "SCORE",
                    value = boardState.score,
                    modifier = Modifier.weight(1f)
                )
                ScoreChip(
                    label = if (isArabic) "أفضل نتيجة" else "BEST",
                    value = maxOf(bestScore, boardState.score),
                    modifier = Modifier.weight(1f)
                )
                ScoreChip(
                    label = if (isArabic) "الحركات" else "MOVES",
                    value = boardState.moves,
                    modifier = Modifier.weight(1f)
                )
            }

            if (boardState.won || boardState.gameOver) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (boardState.won) Color(0xFF065F46) else MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = when {
                            boardState.won && isArabic -> "مبروك! وصلت إلى 2048!"
                            boardState.won -> "You reached 2048!"
                            isArabic -> "انتهت الحركات المتاحة — جرّب جولة جديدة"
                            else -> "Game Over — Tap Restart"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }

            var dragX by remember { mutableFloatStateOf(0f) }
            var dragY by remember { mutableFloatStateOf(0f) }
            val layoutDir = LocalLayoutDirection.current

            androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    dragX = 0f
                                    dragY = 0f
                                },
                                onDrag = { _, amount ->
                                    dragX += amount.x
                                    dragY += amount.y
                                },
                                onDragEnd = {
                                    val threshold = 48f
                                    if (abs(dragX) > abs(dragY) && abs(dragX) > threshold) {
                                        boardState = engine.move(if (dragX > 0) Direction.RIGHT else Direction.LEFT)
                                    } else if (abs(dragY) > threshold) {
                                        boardState = engine.move(if (dragY > 0) Direction.DOWN else Direction.UP)
                                    }
                                }
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        boardState.cells.forEach { row ->
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { value ->
                                    val (bgColor, txtColor) = tileColors(value)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(bgColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (value > 0) {
                                            Text(
                                                text = value.toString(),
                                                color = txtColor,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = when {
                                                    value >= 1024 -> 20.sp
                                                    value >= 128 -> 24.sp
                                                    else -> 28.sp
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

            androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Text(
                    text = if (isArabic) "اسحب اللوحة أو استخدم الأسهم بالأسفل" else "Swipe the board or tap arrow controls",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledTonalIconButton(
                        onClick = { boardState = engine.move(Direction.UP) },
                        modifier = Modifier.size(52.dp).testTag("btn_2048_up")
                    ) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Up")
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        FilledTonalIconButton(
                            onClick = { boardState = engine.move(Direction.LEFT) },
                            modifier = Modifier.size(52.dp).testTag("btn_2048_left")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Left")
                        }
                        FilledTonalIconButton(
                            onClick = { boardState = engine.move(Direction.DOWN) },
                            modifier = Modifier.size(52.dp).testTag("btn_2048_down")
                        ) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Down")
                        }
                        FilledTonalIconButton(
                            onClick = { boardState = engine.move(Direction.RIGHT) },
                            modifier = Modifier.size(52.dp).testTag("btn_2048_right")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Right")
                        }
                    }
                }
            }

            Text(
                text = "Engine: vlibrovs/2048 (MIT License)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScoreChip(label: String, value: Int, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun tileColors(value: Int): Pair<Color, Color> = when (value) {
    0 -> Color(0xFF23304B) to Color.Transparent
    2 -> Color(0xFFEEE4DA) to Color(0xFF3C3A32)
    4 -> Color(0xFFEDE0C8) to Color(0xFF3C3A32)
    8 -> Color(0xFFF2B179) to Color.White
    16 -> Color(0xFFF59563) to Color.White
    32 -> Color(0xFFF67C5F) to Color.White
    64 -> Color(0xFFF65E3B) to Color.White
    128 -> Color(0xFFEDCF72) to Color(0xFF1F2937)
    256 -> Color(0xFFEDCC61) to Color(0xFF1F2937)
    512 -> Color(0xFFEDC850) to Color(0xFF1F2937)
    1024 -> Color(0xFF0EA5E9) to Color.White
    else -> Color(0xFFF59E0B) to Color(0xFF090E1C)
}
