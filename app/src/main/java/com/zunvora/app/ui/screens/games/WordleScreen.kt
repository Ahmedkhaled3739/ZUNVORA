package com.zunvora.app.ui.screens.games

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zunvora.app.R
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import net.opatry.game.wordle.AnswerFlag
import net.opatry.game.wordle.InputState
import net.opatry.game.wordle.State
import net.opatry.game.wordle.WordleRules

@Serializable
private data class WordleSaveData(
    val secretWord: String,
    val guesses: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordleScreen(
    isArabic: Boolean,
    savedStateJson: String?,
    onSaveState: (stateJson: String, summary: String) -> Unit,
    onWin: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val words = remember {
        context.resources.openRawResource(R.raw.words_en_5)
            .bufferedReader()
            .useLines { seq ->
                seq.map { it.trim().uppercase() }
                    .filter { it.length == 5 && it.all { ch -> ch in 'A'..'Z' } }
                    .distinct()
                    .toList()
            }
    }

    fun buildRules(saved: WordleSaveData?): WordleRules {
        val secret = saved?.secretWord?.takeIf { it in words } ?: words.random()
        return WordleRules(words, secret).apply {
            saved?.guesses?.forEach { playWord(it) }
        }
    }

    val restored = remember {
        savedStateJson?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { Json.decodeFromString<WordleSaveData>(raw) }.getOrNull()
        }
    }

    var rules by remember { mutableStateOf(buildRules(restored)) }
    var currentGuess by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var boardVersion by remember { mutableStateOf(0) }

    fun persistNow(r: WordleRules) {
        val guesses = r.state.answers.map { String(it.letters) }
        val summary = if (isArabic) "محاولات ${guesses.size}/6" else "${guesses.size}/6 tries"
        runCatching {
            onSaveState(Json.encodeToString(WordleSaveData(r.selectedWord, guesses)), summary)
        }
    }

    LaunchedEffect(boardVersion) {
        val st = rules.state
        if (st.answers.isNotEmpty()) {
            persistNow(rules)
        }
        if (st is State.Won) {
            onWin((7 - st.answers.size).coerceAtLeast(1) * 100)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (rules.state.answers.isNotEmpty()) {
                persistNow(rules)
            }
        }
    }

    val state = rules.state
    val keyColors = remember(boardVersion, state) {
        val map = mutableMapOf<Char, AnswerFlag>()
        state.answers.forEach { ans ->
            ans.letters.forEachIndexed { idx, ch ->
                val flag = ans.flags[idx]
                val prev = map[ch]
                if (prev == null || flag == AnswerFlag.CORRECT || (flag == AnswerFlag.PRESENT && prev != AnswerFlag.CORRECT)) {
                    map[ch] = flag
                }
            }
        }
        map
    }

    fun submitGuess() {
        val res = rules.playWord(currentGuess)
        when (res) {
            InputState.VALID -> {
                currentGuess = ""
                statusMsg = null
                boardVersion++
            }
            InputState.TOO_SHORT -> statusMsg = if (isArabic) "أدخل 5 أحرف" else "Enter 5 letters"
            InputState.NOT_IN_DICTIONARY -> statusMsg = if (isArabic) "الكلمة غير موجودة بالقاموس" else "Word not in dictionary"
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isArabic) "ووردل الكلمات" else "Wordle Classic") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wordle_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            rules = buildRules(null)
                            currentGuess = ""
                            statusMsg = null
                            boardVersion++
                        },
                        modifier = Modifier.testTag("wordle_reset_button")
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
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state is State.Won || state is State.Lost) {
                val won = state is State.Won
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (won) Color(0xFF065F46) else MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (won) {
                                if (isArabic) "ممتاز! الكلمة: ${rules.selectedWord}" else "Solved! Word: ${rules.selectedWord}"
                            } else {
                                if (isArabic) "الكلمة الصحيحة: ${rules.selectedWord}" else "Answer was: ${rules.selectedWord}"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Button(onClick = {
                            rules = buildRules(null)
                            currentGuess = ""
                            statusMsg = null
                            boardVersion++
                        }) {
                            Text(if (isArabic) "جولة جديدة" else "New Word")
                        }
                    }
                }
            } else if (!statusMsg.isNullOrBlank()) {
                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(statusMsg!!, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                // 6x5 Letter Grid
                Column(
                    modifier = Modifier.widthIn(max = 310.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (row in 0 until 6) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val submitted = state.answers.getOrNull(row)
                            val activeRow = (row == state.answers.size && state is State.Playing)
                            for (col in 0 until 5) {
                                val ch = when {
                                    submitted != null -> submitted.letters[col].toString()
                                    activeRow && col < currentGuess.length -> currentGuess[col].toString()
                                    else -> ""
                                }
                                val bg = when (submitted?.flags?.get(col)) {
                                    AnswerFlag.CORRECT -> Color(0xFF16A34A)
                                    AnswerFlag.PRESENT -> Color(0xFFD97706)
                                    AnswerFlag.ABSENT -> Color(0xFF334155)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .border(
                                            width = 1.5.dp,
                                            color = if (submitted != null) bg else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ch,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                        color = if (submitted != null) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // On-screen Keyboard
                val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
                Column(
                    modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rows.forEachIndexed { rIdx, letters ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (rIdx == 2) {
                                WordleKey(
                                    label = "GO",
                                    bg = MaterialTheme.colorScheme.primary,
                                    fg = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.weight(1.5f)
                                ) { submitGuess() }
                            }
                            letters.forEach { ch ->
                                val flag = keyColors[ch]
                                val bg = when (flag) {
                                    AnswerFlag.CORRECT -> Color(0xFF16A34A)
                                    AnswerFlag.PRESENT -> Color(0xFFD97706)
                                    AnswerFlag.ABSENT -> Color(0xFF334155)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                WordleKey(
                                    label = ch.toString(),
                                    bg = bg,
                                    fg = if (flag != null) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (state is State.Playing && currentGuess.length < 5) {
                                        currentGuess += ch
                                        statusMsg = null
                                    }
                                }
                            }
                            if (rIdx == 2) {
                                WordleKey(
                                    label = "⌫",
                                    bg = MaterialTheme.colorScheme.secondaryContainer,
                                    fg = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1.4f)
                                ) {
                                    if (currentGuess.isNotEmpty()) {
                                        currentGuess = currentGuess.dropLast(1)
                                        statusMsg = null
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Engine: opatry/wordle-kt (MIT License)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WordleKey(
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = fg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
