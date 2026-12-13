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
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.DisposableEffect
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.sanskar.sudokunova.engine.Difficulty
import com.sanskar.sudokunova.engine.HintEngine
import com.sanskar.sudokunova.engine.SudokuBoard
import com.sanskar.sudokunova.engine.SudokuGenerator
import com.zunvora.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Serializable
private data class SudokuSaveData(
    val difficultyOrdinal: Int,
    val initialPuzzle: String,
    val currentPuzzle: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SudokuNovaScreen(
    isArabic: Boolean,
    savedStateJson: String?,
    onSaveState: (stateJson: String, summary: String) -> Unit,
    onWin: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val generator = remember { SudokuGenerator() }
    val hintEngine = remember { HintEngine() }
    val scope = rememberCoroutineScope()

    val restored = remember {
        savedStateJson?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { Json.decodeFromString<SudokuSaveData>(raw) }.getOrNull()
        }
    }

    var difficulty by remember {
        mutableStateOf(
            restored?.difficultyOrdinal?.let { Difficulty.entries.getOrNull(it) } ?: Difficulty.BEGINNER
        )
    }
    var initialBoard by remember {
        mutableStateOf(
            restored?.initialPuzzle?.let { runCatching { SudokuBoard.parse(it) }.getOrNull() }
        )
    }
    var currentBoard by remember {
        mutableStateOf(
            restored?.currentPuzzle?.let { runCatching { SudokuBoard.parse(it) }.getOrNull() }
        )
    }
    var selectedCell by remember { mutableIntStateOf(-1) }
    var isGenerating by remember { mutableStateOf(initialBoard == null || currentBoard == null) }
    var hintMessage by remember { mutableStateOf<String?>(null) }

    fun persistNow(diff: Difficulty, given: SudokuBoard?, board: SudokuBoard?) {
        if (given == null || board == null) return
        val filled = board.clueCount
        val summary = if (isArabic) "${diff.displayName} • $filled/81" else "${diff.displayName} • $filled/81"
        runCatching {
            val payload = SudokuSaveData(
                difficultyOrdinal = diff.ordinal,
                initialPuzzle = given.toPuzzleString(),
                currentPuzzle = board.toPuzzleString()
            )
            onSaveState(Json.encodeToString(payload), summary)
        }
    }

    fun loadPuzzle(diff: Difficulty) {
        isGenerating = true
        hintMessage = null
        selectedCell = -1
        scope.launch {
            val generated = withContext(Dispatchers.Default) {
                generator.generate(diff)
            }
            initialBoard = generated.puzzle
            currentBoard = generated.puzzle
            isGenerating = false
            persistNow(diff, generated.puzzle, generated.puzzle)
        }
    }

    LaunchedEffect(Unit) {
        if (initialBoard == null || currentBoard == null) {
            loadPuzzle(difficulty)
        }
    }

    LaunchedEffect(currentBoard, initialBoard, difficulty) {
        persistNow(difficulty, initialBoard, currentBoard)
    }

    DisposableEffect(Unit) {
        onDispose {
            persistNow(difficulty, initialBoard, currentBoard)
        }
    }

    LaunchedEffect(currentBoard?.isComplete) {
        if (currentBoard?.isComplete == true) {
            onWin(200 + difficulty.ordinal * 100)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isArabic) "سودوكو نوفا" else "SudokuNova") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("sudoku_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { loadPuzzle(difficulty) },
                        modifier = Modifier.testTag("sudoku_reset_button")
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
                listOf(Difficulty.BEGINNER, Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD).forEach { diff ->
                    FilterChip(
                        selected = difficulty == diff,
                        onClick = {
                            difficulty = diff
                            loadPuzzle(diff)
                        },
                        label = { Text(diff.displayName) }
                    )
                }
            }

            if (isGenerating || currentBoard == null || initialBoard == null) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val board = currentBoard!!
                val given = initialBoard!!

                if (board.isComplete) {
                    Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF065F46)) {
                        Text(
                            text = if (isArabic) "ممتاز! حللت اللغز بالكامل!" else "Puzzle Solved!",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                } else if (!hintMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = hintMessage!!,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 390.dp)
                            .fillMaxWidth()
                            .border(2.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        for (r in 0 until 9) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (c in 0 until 9) {
                                    val idx = r * 9 + c
                                    val value = board.valueAt(idx)
                                    val isGiven = given.valueAt(idx) != SudokuBoard.EMPTY
                                    val isSelected = selectedCell == idx
                                    val hasConflict = board.hasConflict(idx)

                                    val cellBg = when {
                                        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                        hasConflict -> MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
                                        isGiven -> MaterialTheme.colorScheme.surfaceVariant
                                        else -> MaterialTheme.colorScheme.surface
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .background(cellBg)
                                            .border(
                                                width = if (c % 3 == 2 || r % 3 == 2) 1.dp else 0.5.dp,
                                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                            )
                                            .clickable { selectedCell = idx },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (value != SudokuBoard.EMPTY) {
                                            Text(
                                                text = value.toString(),
                                                fontSize = 16.sp,
                                                fontWeight = if (isGiven) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    hasConflict -> MaterialTheme.colorScheme.error
                                                    isGiven -> MaterialTheme.colorScheme.onSurface
                                                    else -> MaterialTheme.colorScheme.primary
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.widthIn(max = 390.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val hint = hintEngine.nextHint(board)
                            if (hint != null) {
                                currentBoard = board.withValue(hint.cellIndex, hint.value)
                                selectedCell = hint.cellIndex
                                hintMessage = "${hint.technique.name}: R${hint.cellIndex / 9 + 1}C${hint.cellIndex % 9 + 1} = ${hint.value}"
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("sudoku_hint_button")
                    ) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null)
                        Text(if (isArabic) " تلميح ذكي" else " Smart Hint")
                    }
                    OutlinedButton(
                        onClick = {
                            if (selectedCell in 0 until 81 && given.valueAt(selectedCell) == SudokuBoard.EMPTY) {
                                currentBoard = board.withValue(selectedCell, SudokuBoard.EMPTY)
                            }
                        },
                        modifier = Modifier.testTag("sudoku_erase_button")
                    ) {
                        Icon(Icons.Filled.Backspace, contentDescription = null)
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.widthIn(max = 390.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (num in 1..9) {
                            OutlinedButton(
                                onClick = {
                                    if (selectedCell in 0 until 81 && given.valueAt(selectedCell) == SudokuBoard.EMPTY) {
                                        currentBoard = board.withValue(selectedCell, num)
                                        hintMessage = null
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                            ) {
                                Text(num.toString(), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Text(
                text = "Engine: sanskarIN/SudokuNova (MIT License)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
