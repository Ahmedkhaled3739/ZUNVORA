package com.zunvora.app.ui.screens.games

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zunvora.app.ui.LocalZunvoraFeedback
import com.zunvora.app.ui.theme.ZunCoral
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunEmerald
import com.zunvora.app.ui.theme.ZunGold
import kotlinx.coroutines.delay
import kotlin.random.Random

// 1. Memory Match (sromku/memory-game inspired 4x3, 4x4, 6x4 grids)
@Composable
fun MemoryMatchGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val icons = listOf("🚀", "⚡", "💎", "🔥", "🎯", "👑", "🍀", "🎲", "🦊", "🌟", "⚽", "🎮")
    var colsRows by remember { mutableStateOf(4 to 4) }
    var cards by remember { mutableStateOf(emptyList<String>()) }
    var revealed by remember { mutableStateOf(emptySet<Int>()) }
    var matched by remember { mutableStateOf(emptySet<Int>()) }
    var locked by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    fun newBoard(dims: Pair<Int, Int>) {
        val total = dims.first * dims.second
        val pairs = icons.take(total / 2)
        colsRows = dims
        cards = (pairs + pairs).shuffled()
        revealed = emptySet()
        matched = emptySet()
        locked = false
        moves = 0
        won = false
    }

    LaunchedEffect(Unit) { newBoard(4 to 4) }

    LaunchedEffect(revealed.size) {
        if (revealed.size == 2) {
            locked = true
            delay(520)
            val pair = revealed.toList()
            if (pair.size == 2 && cards[pair[0]] == cards[pair[1]]) {
                val nextMatched = matched + pair[0] + pair[1]
                matched = nextMatched
                feedback.score()
                if (nextMatched.size == cards.size) {
                    won = true
                    feedback.win()
                    val score = (cards.size * 35 - moves * 4).coerceAtLeast(80)
                    onScoreUpdate(score)
                }
            }
            revealed = emptySet()
            locked = false
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "مطابقة الذاكرة" else "Memory Match",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { newBoard(colsRows) }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(4 to 3, 4 to 4, 4 to 6).forEach { dims ->
                FilterChip(
                    selected = colsRows == dims,
                    onClick = {
                        feedback.tap()
                        newBoard(dims)
                    },
                    label = { Text("${dims.first}x${dims.second}") }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "الأزواج" else "Pairs",
                value = "${matched.size / 2}/${cards.size / 2}",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "المحاولات" else "Flips",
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
                headline = if (isArabic) "ذاكرة حديدية!" else "All Pairs Matched!",
                detail = if (isArabic) "أكملت اللوحة في $moves محاولة" else "Completed in $moves turns",
                buttonLabel = if (isArabic) "لعب مجددًا" else "Play Again",
                onAction = { newBoard(colsRows) }
            )
        }

        val (cols, rows) = colsRows
        if (cards.size == cols * rows) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until cols) {
                            val idx = r * cols + c
                            val isUp = idx in revealed || idx in matched
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            idx in matched -> ZunEmerald.copy(alpha = 0.28f)
                                            isUp -> ZunCyanBright.copy(alpha = 0.22f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .border(
                                        1.5.dp,
                                        if (idx in matched) ZunEmerald else if (isUp) ZunCyanBright else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable(enabled = !locked && !isUp && !won) {
                                        val nextRev = revealed + idx
                                        revealed = nextRev
                                        if (nextRev.size == 2) moves++
                                        feedback.tap()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isUp) cards[idx] else "?",
                                    fontSize = if (rows == 6) 22.sp else 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUp) MaterialTheme.colorScheme.onSurface else ZunCyanBright
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 2. Simon Echo (4-Quadrant Audio & Light Memory Sequence)
@Composable
fun SimonEchoGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    val padColors = listOf(ZunEmerald, ZunCoral, ZunGold, ZunCyanBright)
    val padFreqs = listOf(392.0, 523.25, 659.25, 783.99)

    var sequence by remember { mutableStateOf(listOf(Random.nextInt(4))) }
    var userIdx by remember { mutableIntStateOf(0) }
    var litPad by remember { mutableIntStateOf(-1) }
    var showingSeq by remember { mutableStateOf(true) }
    var gameOver by remember { mutableStateOf(false) }
    var roundTrigger by remember { mutableIntStateOf(0) }

    fun restart() {
        sequence = listOf(Random.nextInt(4))
        userIdx = 0
        litPad = -1
        gameOver = false
        showingSeq = true
        roundTrigger++
    }

    LaunchedEffect(roundTrigger) {
        showingSeq = true
        delay(350)
        for (pad in sequence) {
            litPad = pad
            feedback.tone(padFreqs[pad])
            delay(360)
            litPad = -1
            delay(150)
        }
        showingSeq = false
        userIdx = 0
    }

    fun tapPad(pad: Int) {
        if (showingSeq || gameOver) return
        litPad = pad
        feedback.tone(padFreqs[pad])
        if (sequence[userIdx] == pad) {
            if (userIdx == sequence.lastIndex) {
                val nextScore = sequence.size * 25
                onScoreUpdate(nextScore)
                sequence = sequence + Random.nextInt(4)
                roundTrigger++
            } else {
                userIdx++
            }
        } else {
            gameOver = true
            feedback.lose()
        }
    }

    LaunchedEffect(litPad) {
        if (!showingSeq && litPad >= 0) {
            delay(180)
            litPad = -1
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "ذاكرة الأضواء" else "Simon Echo",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = { restart() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "الطول" else "Round",
                value = "${sequence.size}",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الحالة" else "Phase",
                value = when {
                    gameOver -> if (isArabic) "انتهت" else "Over"
                    showingSeq -> if (isArabic) "شاهد" else "Watch"
                    else -> if (isArabic) "دورك" else "Repeat"
                },
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (gameOver) {
            GameResultBanner(
                headline = if (isArabic) "خطأ في التسلسل!" else "Wrong Sequence!",
                detail = if (isArabic) "وصلت إلى طول ${(sequence.size - 1).coerceAtLeast(0)}" else "Reached length ${(sequence.size - 1).coerceAtLeast(0)}",
                buttonLabel = if (isArabic) "حاول مجددًا" else "Retry",
                onAction = { restart() }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF090F1E),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (r in 0 until 2) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (c in 0 until 2) {
                            val idx = r * 2 + c
                            val active = litPad == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(if (active) padColors[idx] else padColors[idx].copy(alpha = 0.32f))
                                    .border(
                                        width = if (active) 3.dp else 1.5.dp,
                                        color = if (active) Color.White else padColors[idx],
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .clickable(enabled = !showingSeq && !gameOver) { tapPad(idx) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// 3. Lucky Draw Poker (5-card classic Hold & Draw video poker)
private data class PCard(val rank: Int, val suit: Int) {
    fun rankText(): String = when (rank) {
        11 -> "J"; 12 -> "Q"; 13 -> "K"; 14 -> "A"; else -> "$rank"
    }
    fun suitText(): String = listOf("♠", "♥", "♦", "♣")[suit]
    fun isRed(): Boolean = suit == 1 || suit == 2
}

@Composable
fun VideoPokerGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var credits by remember { mutableIntStateOf(500) }
    var deck by remember { mutableStateOf(emptyList<PCard>()) }
    var hand by remember { mutableStateOf(emptyList<PCard>()) }
    var holds by remember { mutableStateOf(List(5) { false }) }
    var phase by remember { mutableIntStateOf(0) } // 0=ready/deal, 1=holding/draw, 2=evaluated
    var resultTitle by remember { mutableStateOf("") }
    var lastWin by remember { mutableIntStateOf(0) }

    fun newDeck(): MutableList<PCard> = buildList {
        for (s in 0 until 4) for (r in 2..14) add(PCard(r, s))
    }.shuffled().toMutableList()

    fun evaluateHand(h: List<PCard>): Pair<String, Int> {
        val ranks = h.map { it.rank }.sorted()
        val counts = h.groupingBy { it.rank }.eachCount().values.sortedDescending()
        val flush = h.map { it.suit }.distinct().size == 1
        val straight = (ranks.distinct().size == 5 && ranks.last() - ranks.first() == 4) ||
            ranks == listOf(2, 3, 4, 5, 14)

        return when {
            flush && ranks == listOf(10, 11, 12, 13, 14) -> (if (isArabic) "رويال فلاش!" else "Royal Flush!") to 4000
            flush && straight -> (if (isArabic) "ستريت فلاش!" else "Straight Flush!") to 1000
            counts == listOf(4, 1) -> (if (isArabic) "أربعة متشابهة!" else "Four of a Kind!") to 500
            counts == listOf(3, 2) -> (if (isArabic) "فول هاوس!" else "Full House!") to 250
            flush -> (if (isArabic) "فلاش!" else "Flush!") to 180
            straight -> (if (isArabic) "ستريت!" else "Straight!") to 120
            counts == listOf(3, 1, 1) -> (if (isArabic) "ثلاثة متشابهة!" else "Three of a Kind!") to 80
            counts == listOf(2, 2, 1) -> (if (isArabic) "زوجان!" else "Two Pair!") to 50
            counts == listOf(2, 1, 1, 1) && h.groupingBy { it.rank }.eachCount().any { it.value == 2 && it.key >= 11 } ->
                (if (isArabic) "جاكس أو أعلى" else "Jacks or Better") to 25
            else -> (if (isArabic) "لا يوجد تطابق" else "No Winning Hand") to 0
        }
    }

    fun deal() {
        val d = newDeck()
        if (credits < 25) credits = 500
        credits -= 25
        hand = d.take(5)
        deck = d.drop(5)
        holds = List(5) { false }
        phase = 1
        resultTitle = if (isArabic) "اختر الأوراق للاحتفاظ بها ثم اسحب" else "Tap cards to HOLD, then Draw"
        lastWin = 0
        feedback.tap()
    }

    fun draw() {
        val remaining = deck.toMutableList()
        val nextHand = hand.mapIndexed { idx, c ->
            if (holds[idx]) c else remaining.removeAt(0)
        }
        hand = nextHand
        deck = remaining
        val (title, payout) = evaluateHand(nextHand)
        resultTitle = title
        lastWin = payout
        credits += payout
        phase = 2
        if (payout > 0) {
            feedback.win()
            onScoreUpdate(credits)
        } else {
            feedback.lose()
        }
    }

    LaunchedEffect(Unit) { deal() }

    ZunvoraGameScaffold(
        title = if (isArabic) "بوكر الأوراق" else "Lucky Draw Poker",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = {
            credits = 500
            deal()
        }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudStatPill(
                label = if (isArabic) "الرصيد" else "Credits",
                value = "$credits",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "آخر ربح" else "Payout",
                value = "+$lastWin",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = resultTitle,
                modifier = Modifier.padding(14.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            hand.forEachIndexed { idx, card ->
                val held = holds[idx]
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.66f)
                        .clickable(enabled = phase == 1) {
                            val next = holds.toMutableList()
                            next[idx] = !held
                            holds = next
                            feedback.tap()
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(if (held) 3.dp else 1.5.dp, if (held) ZunGold else Color(0xFF94A3B8))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (held) (if (isArabic) "تثبيت" else "HOLD") else "",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = ZunGold
                        )
                        Text(
                            text = "${card.rankText()}\n${card.suitText()}",
                            textAlign = TextAlign.Center,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = if (card.isRed()) Color(0xFFDC2626) else Color(0xFF0F172A)
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { if (phase == 1) draw() else deal() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = if (phase == 1) ZunEmerald else ZunCyanBright)
        ) {
            Text(
                text = if (phase == 1) (if (isArabic) "اسحب الأوراق الجديدة" else "Draw Cards")
                else (if (isArabic) "جولة جديدة (25)" else "Deal New Hand (25)"),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// 4. Whack-A-Critter (3x3 45s rapid tap skill + golden bonus + bomb decoy)
@Composable
fun WhackCrittersGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    // 0=empty, 1=critter (+10), 2=gold star (+30), 3=bomb (-25)
    var holes by remember { mutableStateOf(List(9) { 0 }) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(45) }
    var combo by remember { mutableIntStateOf(0) }

    fun reset() {
        holes = List(9) { 0 }
        score = 0
        timeLeft = 45
        combo = 0
    }

    LaunchedEffect(timeLeft) {
        if (timeLeft > 0) {
            delay(1000)
            timeLeft--
            if (timeLeft == 0) {
                holes = List(9) { 0 }
                feedback.win()
                onScoreUpdate(score.coerceAtLeast(0))
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            val interval = (720L - score * 2L).coerceIn(330L, 720L)
            delay(interval)
            if (timeLeft > 0) {
                val next = MutableList(9) { 0 }
                val activeCount = if (timeLeft < 18) 3 else 2
                repeat(activeCount) {
                    val slot = Random.nextInt(9)
                    val roll = Random.nextInt(100)
                    next[slot] = when {
                        roll < 18 -> 3
                        roll < 36 -> 2
                        else -> 1
                    }
                }
                holes = next
            }
        }
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "سرعة النقر" else "Whack-A-Critter",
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
                label = if (isArabic) "الوقت" else "Time",
                value = "${timeLeft}s",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                label = if (isArabic) "الأفضل" else "Best",
                value = "$bestScore",
                modifier = Modifier.weight(1f)
            )
        }

        if (timeLeft == 0) {
            GameResultBanner(
                headline = if (isArabic) "انتهى الوقت!" else "Time's Up!",
                detail = if (isArabic) "نقاطك: $score" else "Final Score: $score",
                buttonLabel = if (isArabic) "العب مجددًا" else "Play Again",
                onAction = { reset() }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0A1120),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (r in 0 until 3) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (c in 0 until 3) {
                            val idx = r * 3 + c
                            val item = holes[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        when (item) {
                                            1 -> ZunEmerald.copy(alpha = 0.25f)
                                            2 -> ZunGold.copy(alpha = 0.28f)
                                            3 -> ZunCoral.copy(alpha = 0.28f)
                                            else -> Color(0xFF1E293B)
                                        }
                                    )
                                    .border(
                                        1.5.dp,
                                        when (item) {
                                            1 -> ZunEmerald
                                            2 -> ZunGold
                                            3 -> ZunCoral
                                            else -> Color(0xFF334155)
                                        },
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clickable(enabled = item != 0 && timeLeft > 0) {
                                        val next = holes.toMutableList()
                                        next[idx] = 0
                                        holes = next
                                        when (item) {
                                            1 -> {
                                                combo++
                                                score += 10 + (combo / 5) * 5
                                                feedback.score()
                                            }
                                            2 -> {
                                                combo++
                                                score += 30
                                                feedback.win()
                                            }
                                            3 -> {
                                                combo = 0
                                                score = (score - 25).coerceAtLeast(0)
                                                feedback.lose()
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (item) {
                                        1 -> "🐹"
                                        2 -> "🌟"
                                        3 -> "💣"
                                        else -> "•"
                                    },
                                    fontSize = if (item == 0) 20.sp else 36.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. Reflex Rush (Reaction ms burst + Stroop color-target rounds)
@Composable
fun ReactionDashGameScreen(
    isArabic: Boolean,
    bestScore: Int,
    onScoreUpdate: (Int) -> Unit,
    onBack: () -> Unit
) {
    val feedback = LocalZunvoraFeedback.current
    var mode by remember { mutableIntStateOf(0) } // 0=Reflex Burst, 1=Color Target
    // Reflex state: 0=idle, 1=wait(red), 2=go(green), 3=result/early
    var reflexState by remember { mutableIntStateOf(0) }
    var goTimeMs by remember { mutableLongStateOf(0L) }
    var lastMs by remember { mutableIntStateOf(0) }
    var bestMs by remember { mutableIntStateOf(9999) }

    // Stroop state
    val stroopColors = listOf(
        Triple("RED", "أحمر", ZunCoral),
        Triple("GREEN", "أخضر", ZunEmerald),
        Triple("BLUE", "أزرق", ZunCyanBright),
        Triple("GOLD", "ذهبي", ZunGold)
    )
    var targetWordIdx by remember { mutableIntStateOf(0) }
    var inkColorIdx by remember { mutableIntStateOf(1) }
    var stroopScore by remember { mutableIntStateOf(0) }
    var stroopTime by remember { mutableIntStateOf(30) }

    LaunchedEffect(reflexState) {
        if (mode == 0 && reflexState == 1) {
            delay(Random.nextLong(1300L, 3300L))
            if (reflexState == 1) {
                reflexState = 2
                goTimeMs = System.currentTimeMillis()
                feedback.tone(720.0)
            }
        }
    }

    LaunchedEffect(mode, stroopTime) {
        if (mode == 1 && stroopTime > 0) {
            delay(1000)
            stroopTime--
            if (stroopTime == 0) {
                feedback.win()
                onScoreUpdate(stroopScore)
            }
        }
    }

    fun nextStroop() {
        targetWordIdx = Random.nextInt(4)
        inkColorIdx = Random.nextInt(4)
    }

    ZunvoraGameScaffold(
        title = if (isArabic) "اختبار رد الفعل" else "Reflex Rush",
        isArabic = isArabic,
        onBack = onBack,
        onRestart = {
            if (mode == 0) {
                reflexState = 1
            } else {
                stroopScore = 0
                stroopTime = 30
                nextStroop()
            }
        }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == 0,
                onClick = {
                    feedback.tap()
                    mode = 0
                    reflexState = 0
                },
                label = { Text(if (isArabic) "سرعة الاستجابة" else "Reflex Speed") }
            )
            FilterChip(
                selected = mode == 1,
                onClick = {
                    feedback.tap()
                    mode = 1
                    stroopScore = 0
                    stroopTime = 30
                    nextStroop()
                },
                label = { Text(if (isArabic) "تطابق الألوان" else "Color Focus") }
            )
        }

        if (mode == 0) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HudStatPill(
                    label = if (isArabic) "آخر قياس" else "Last",
                    value = if (lastMs == 0) "--" else "${lastMs}ms",
                    modifier = Modifier.weight(1f)
                )
                HudStatPill(
                    label = if (isArabic) "الأسرع" else "Best",
                    value = if (bestMs >= 9999) "--" else "${bestMs}ms",
                    modifier = Modifier.weight(1f)
                )
                HudStatPill(
                    label = if (isArabic) "الأعلى نقاطًا" else "Top Pts",
                    value = "$bestScore",
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable {
                        when (reflexState) {
                            0, 3 -> {
                                reflexState = 1
                                feedback.tap()
                            }
                            1 -> {
                                reflexState = 3
                                lastMs = 0
                                feedback.lose()
                            }
                            2 -> {
                                val ms = (System.currentTimeMillis() - goTimeMs).toInt().coerceAtLeast(1)
                                lastMs = ms
                                if (ms < bestMs) bestMs = ms
                                reflexState = 3
                                feedback.win()
                                onScoreUpdate((1000 - ms).coerceAtLeast(100))
                            }
                        }
                    },
                shape = RoundedCornerShape(24.dp),
                color = when (reflexState) {
                    1 -> ZunCoral
                    2 -> ZunEmerald
                    else -> Color(0xFF1E293B)
                },
                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = when (reflexState) {
                            0 -> if (isArabic) "اضغط للبدء" else "Tap to Start"
                            1 -> if (isArabic) "انتظر اللون الأخضر..." else "Wait for Green..."
                            2 -> if (isArabic) "اضغط الآن!" else "TAP NOW!"
                            else -> if (lastMs > 0) {
                                if (isArabic) "سرعتك: ${lastMs} مللي ثانية\nاضغط للمحاولة مجددًا"
                                else "Reaction: ${lastMs} ms\nTap to try again"
                            } else {
                                if (isArabic) "مبكر جدًا! اضغط للمحاولة"
                                else "Too early! Tap to retry"
                            }
                        },
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HudStatPill(
                    label = if (isArabic) "النقاط" else "Score",
                    value = "$stroopScore",
                    modifier = Modifier.weight(1f)
                )
                HudStatPill(
                    label = if (isArabic) "الوقت" else "Time",
                    value = "${stroopTime}s",
                    modifier = Modifier.weight(1f)
                )
            }

            if (stroopTime == 0) {
                GameResultBanner(
                    headline = if (isArabic) "انتهت الجولة!" else "Round Complete!",
                    detail = if (isArabic) "مجموعك: $stroopScore" else "Score: $stroopScore",
                    buttonLabel = if (isArabic) "جولة جديدة" else "Play Again",
                    onAction = {
                        stroopScore = 0
                        stroopTime = 30
                        nextStroop()
                    }
                )
            } else {
                Text(
                    text = if (isArabic) "اختر الزر المطابق للون الحبر وليس النص!"
                    else "Tap the button matching the INK COLOR, not the text!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF0A1120)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val wordItem = stroopColors[targetWordIdx]
                        val inkItem = stroopColors[inkColorIdx]
                        Text(
                            text = if (isArabic) wordItem.second else wordItem.first,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Black,
                            color = inkItem.third
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (r in 0 until 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (c in 0 until 2) {
                                val idx = r * 2 + c
                                val item = stroopColors[idx]
                                Button(
                                    onClick = {
                                        if (idx == inkColorIdx) {
                                            stroopScore += 20
                                            feedback.score()
                                        } else {
                                            stroopScore = (stroopScore - 10).coerceAtLeast(0)
                                            feedback.lose()
                                        }
                                        nextStroop()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(58.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = item.third)
                                ) {
                                    Text(
                                        text = if (isArabic) item.second else item.first,
                                        color = Color.White,
                                        fontWeight = FontWeight.Black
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
