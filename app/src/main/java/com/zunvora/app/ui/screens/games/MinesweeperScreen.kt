package com.zunvora.app.ui.screens.games

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.minesweeper.game.CellStatus
import com.arkivanov.minesweeper.game.CellValue
import com.arkivanov.minesweeper.game.GameStatus
import com.arkivanov.minesweeper.game.MinesweeperEngine
import com.arkivanov.minesweeper.game.MinesweeperIntent
import com.arkivanov.minesweeper.game.by
import com.arkivanov.minesweeper.game.isFlagged
import com.arkivanov.minesweeper.game.isMine
import com.arkivanov.minesweeper.game.isOpen
import com.arkivanov.minesweeper.game.isOver
import com.zunvora.app.R
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinesweeperScreen(
    isArabic: Boolean,
    onWin: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var presetIndex by remember { mutableStateOf(0) }
    val presets = listOf(
        Triple(8, 8, 10),
        Triple(9, 11, 18),
        Triple(10, 12, 26)
    )
    var state by remember { mutableStateOf(MinesweeperEngine.newGameState(8, 8, 10)) }
    var flagMode by remember { mutableStateOf(false) }

    LaunchedEffect(state.gameStatus) {
        while (state.gameStatus == GameStatus.STARTED) {
            delay(1000)
            state = MinesweeperEngine.reduce(state, MinesweeperIntent.TickTimer)
        }
    }

    LaunchedEffect(state.gameStatus) {
        if (state.gameStatus == GameStatus.WIN) {
            val score = (1000 - state.timer).coerceAtLeast(100) + state.maxMines * 20
            onWin(score)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isArabic) "كاسحة الألغام" else "Minesweeper") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("minesweeper_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val (w, h, m) = presets[presetIndex]
                            state = MinesweeperEngine.newGameState(w, h, m)
                        },
                        modifier = Modifier.testTag("minesweeper_reset_button")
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val labels = if (isArabic) listOf("سهل 8×8", "متوسط 9×11", "صعب 10×12") else listOf("Easy 8×8", "Medium 9×11", "Hard 10×12")
                labels.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = presetIndex == idx,
                        onClick = {
                            presetIndex = idx
                            val (w, h, m) = presets[idx]
                            state = MinesweeperEngine.newGameState(w, h, m)
                        },
                        label = { Text(label) }
                    )
                }
            }

            Row(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val flagsCount = state.grid.values.count { it.status.isFlagged }
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                    Text(
                        text = "💣 ${(state.maxMines - flagsCount)}   ⏱ ${state.timer}s",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                FilterChip(
                    selected = flagMode,
                    onClick = { flagMode = !flagMode },
                    leadingIcon = {
                        Icon(
                            imageVector = if (flagMode) Icons.Filled.Flag else Icons.Filled.TouchApp,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text(
                            if (flagMode) {
                                if (isArabic) "وضع العلم" else "Flag Mode"
                            } else {
                                if (isArabic) "وضع الكشف" else "Reveal Mode"
                            }
                        )
                    },
                    modifier = Modifier.testTag("minesweeper_flag_toggle")
                )
            }

            if (state.gameStatus.isOver) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (state.gameStatus == GameStatus.WIN) Color(0xFF065F46) else MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = when (state.gameStatus) {
                            GameStatus.WIN -> if (isArabic) "أحسنت! كشفت كل الألغام!" else "Victory! Field Cleared!"
                            else -> if (isArabic) "انفجر لغم! اضغط إعادة المحاولة" else "Boom! Tap Restart to try again."
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(
                    modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (y in 0 until state.height) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (x in 0 until state.width) {
                                val cell = state.grid[x by y]
                                val isOpen = cell?.status?.isOpen == true
                                val isFlagged = cell?.status?.isFlagged == true
                                val isMine = cell?.value?.isMine == true
                                val showMine = isMine && (isOpen || state.gameStatus == GameStatus.FAILED)

                                val bg = when {
                                    showMine -> MaterialTheme.colorScheme.error
                                    isOpen -> MaterialTheme.colorScheme.surface
                                    isFlagged -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(bg)
                                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                        .clickable(enabled = !state.gameStatus.isOver) {
                                            if (flagMode && cell?.status is CellStatus.Closed) {
                                                state = MinesweeperEngine.reduce(state, MinesweeperIntent.ToggleFlag(x, y))
                                            } else if (!flagMode) {
                                                state = MinesweeperEngine.reduce(state, MinesweeperIntent.PressCell(x, y))
                                                state = MinesweeperEngine.reduce(state, MinesweeperIntent.ReleaseCells(x, y))
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        showMine -> Text("💣", fontSize = 14.sp)
                                        isFlagged -> Text("🚩", fontSize = 14.sp)
                                        isOpen -> {
                                            val num = (cell?.value as? CellValue.Number)?.number ?: 0
                                            if (num > 0) {
                                                Text(
                                                    text = num.toString(),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = numberColor(num)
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

            Text(
                text = "Engine: arkivanov/Minesweeper (Apache-2.0)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun numberColor(n: Int): Color = when (n) {
    1 -> Color(0xFF38BDF8)
    2 -> Color(0xFF10B981)
    3 -> Color(0xFFF43F5E)
    4 -> Color(0xFFA78BFA)
    else -> Color(0xFFF59E0B)
}
