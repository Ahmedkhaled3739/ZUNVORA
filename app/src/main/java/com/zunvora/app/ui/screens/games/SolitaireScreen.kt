package com.zunvora.app.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zunvora.app.R
import com.zunvora.app.ui.theme.ZunGold
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.arhan.solitaire.game.GameLogic
import org.arhan.solitaire.model.Card
import org.arhan.solitaire.model.GameState
import org.arhan.solitaire.model.Pile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolitaireScreen(
    isArabic: Boolean,
    savedStateJson: String?,
    onSaveState: (stateJson: String, summary: String) -> Unit,
    onWin: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var state by remember {
        val restored = savedStateJson?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { Json.decodeFromString<GameState>(raw) }.getOrNull()
        }
        mutableStateOf(restored ?: GameLogic.createInitialGameState())
    }
    var selectedCard by remember { mutableStateOf<Card?>(null) }
    val won = remember(state) { GameLogic.isGameWon(state) }

    fun persistNow(cur: GameState) {
        val foundationCards = cur.foundation.sumOf { it.size }
        val summary = if (isArabic) "$foundationCards/52 بطاقة • ${cur.moves} حركة" else "$foundationCards/52 placed • ${cur.moves} moves"
        runCatching { onSaveState(Json.encodeToString(cur), summary) }
    }

    LaunchedEffect(state) {
        if (state.moves > 0) persistNow(state)
    }

    LaunchedEffect(won) {
        if (won) {
            onWin((1500 - state.moves * 4).coerceAtLeast(300))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (state.moves > 0) persistNow(state)
        }
    }

    fun handleCardTap(card: Card) {
        if (!card.faceUp) return
        val curSel = selectedCard
        if (curSel == null) {
            // Try direct auto-move if double-intuitive or select first
            selectedCard = card
        } else if (curSel == card) {
            // Second tap on same card attempts quick auto-move!
            val quickMove = GameLogic.findValidMove(state, card)
            if (quickMove != null) {
                state = GameLogic.executeMove(state, quickMove)
            }
            selectedCard = null
        } else {
            val validMove = GameLogic.findValidMove(state, curSel)
            if (validMove != null && validMove.second.cards.contains(card)) {
                state = GameLogic.executeMove(state, validMove)
                selectedCard = null
            } else {
                selectedCard = card
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isArabic) "سوليتير كلوندايك" else "Klondike Solitaire") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("solitaire_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            selectedCard = null
                            state = GameLogic.createInitialGameState()
                            persistNow(state)
                        },
                        modifier = Modifier.testTag("solitaire_reset_button")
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
                .background(Color(0xFF0B3B2E))
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val placed = state.foundation.sumOf { it.size }
                Text(
                    text = if (isArabic) "الحركات: ${state.moves}  •  الهدف: $placed/52" else "Moves: ${state.moves}  •  Placed: $placed/52",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (isArabic) "اضغط مرتين للتحريك السريع" else "Tap twice to auto-move",
                    color = Color(0xFFA7F3D0),
                    style = MaterialTheme.typography.labelSmall
                )
            }

            if (won) {
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF065F46), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "تهانينا! أنهيت لعبة السوليتير بنجاح!" else "You Won Solitaire!",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                // Top Row: Stock, Waste, Spacer, 4 Foundations
                Row(
                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Stock
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (state.stock.isEmpty) Color(0xFF115E49) else Color(0xFF1D4ED8),
                        border = BorderStroke(1.5.dp, Color(0xFF93C5FD)),
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp)
                            .clickable {
                                selectedCard = null
                                state = GameLogic.drawOrCycleStock(state)
                            }
                            .testTag("solitaire_stock_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (state.stock.isEmpty) "↻" else "${state.stock.size}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }

                    // Waste
                    val wasteTop = state.waste.topCard
                    Box(modifier = Modifier.weight(1f).height(66.dp)) {
                        if (wasteTop != null) {
                            SolitaireCardBox(
                                card = wasteTop,
                                isSelected = selectedCard == wasteTop,
                                onClick = { handleCardTap(wasteTop) }
                            )
                        } else {
                            EmptySlot("•")
                        }
                    }

                    Spacer(Modifier.weight(0.5f))

                    // 4 Foundations
                    state.foundation.forEach { pile ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(66.dp)
                                .clickable {
                                    val sel = selectedCard
                                    if (sel != null) {
                                        val valid = GameLogic.findValidMove(state, sel)
                                        if (valid != null && valid.second.type == Pile.Type.FOUNDATION) {
                                            state = GameLogic.executeMove(state, valid)
                                            selectedCard = null
                                        }
                                    }
                                }
                        ) {
                            val top = pile.topCard
                            if (top != null) {
                                SolitaireCardBox(card = top, isSelected = false, onClick = {})
                            } else {
                                EmptySlot("A")
                            }
                        }
                    }
                }

                // Tableau (7 columns)
                Row(
                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    state.tableau.forEachIndexed { colIdx, pile ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height((260 + pile.size * 22).dp)
                                .clickable(enabled = pile.isEmpty) {
                                    val sel = selectedCard
                                    if (sel != null) {
                                        val valid = GameLogic.findValidMove(state, sel)
                                        if (valid != null && valid.second == pile) {
                                            state = GameLogic.executeMove(state, valid)
                                            selectedCard = null
                                        }
                                    }
                                }
                        ) {
                            if (pile.isEmpty) {
                                EmptySlot("K", modifier = Modifier.fillMaxWidth().height(64.dp))
                            } else {
                                pile.cards.forEachIndexed { idx, card ->
                                    Box(modifier = Modifier.offset(y = (idx * 22).dp)) {
                                        SolitaireCardBox(
                                            card = card,
                                            isSelected = selectedCard == card,
                                            onClick = { handleCardTap(card) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Engine: antonarhipov/compose-solitaire (MIT License)",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFA7F3D0)
            )
        }
    }
}

@Composable
private fun SolitaireCardBox(
    card: Card,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = if (card.faceUp) Color.White else Color(0xFF1E3A8A),
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = if (isSelected) ZunGold else Color(0xFF94A3B8)
        ),
        shadowElevation = if (card.faceUp) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable(enabled = card.faceUp, onClick = onClick)
    ) {
        if (card.faceUp) {
            val txtColor = if (card.isRed) Color(0xFFDC2626) else Color(0xFF0F172A)
            Column(
                modifier = Modifier.fillMaxSize().padding(3.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${card.rank.label}${card.suit.symbol}",
                    color = txtColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = card.suit.symbol,
                    color = txtColor,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun EmptySlot(label: String, modifier: Modifier = Modifier.fillMaxSize()) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = Color(0xFF0E4D3C),
        border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = Color(0xFFA7F3D0), fontWeight = FontWeight.Bold)
        }
    }
}
