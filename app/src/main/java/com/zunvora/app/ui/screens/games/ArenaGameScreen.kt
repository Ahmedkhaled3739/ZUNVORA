package com.zunvora.app.ui.screens.games

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.zunvora.app.R
import com.zunvora.app.games.arena.ArenaLogic
import com.zunvora.app.ui.AuthUserUi
import com.zunvora.app.ui.OnlineRoomState
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunGold

private enum class ArenaMode { VS_AI, LOCAL_2P, ONLINE_ROOM }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArenaGameScreen(
    isConnect4: Boolean,
    isArabic: Boolean,
    isOnline: Boolean,
    authUser: AuthUserUi?,
    onlineRoom: OnlineRoomState,
    onCreateOnlineRoom: () -> Unit,
    onJoinOnlineRoom: (String) -> Unit,
    onPlayOnlineCell: (Int) -> Unit,
    onLeaveOnlineRoom: () -> Unit,
    onSignInRequested: () -> Unit,
    onRecordWin: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        onLeaveOnlineRoom()
        onBack()
    }

    DisposableEffect(Unit) {
        onDispose { onLeaveOnlineRoom() }
    }

    var mode by remember { mutableStateOf(ArenaMode.VS_AI) }

    // Connect 4 state
    var c4Board by remember { mutableStateOf(ArenaLogic.emptyConnect4Board()) }
    var c4Turn by remember { mutableIntStateOf(1) }
    var c4Result by remember { mutableStateOf<Pair<Int, List<Int>>?>(null) }

    // XO Offline state
    var xoBoard by remember { mutableStateOf(List(9) { "" }) }
    var xoTurn by remember { mutableStateOf("X") }
    var xoResult by remember { mutableStateOf<Pair<String, List<Int>>?>(null) }

    var roomCodeInput by remember { mutableStateOf("") }

    fun resetLocal() {
        c4Board = ArenaLogic.emptyConnect4Board()
        c4Turn = 1
        c4Result = null
        xoBoard = List(9) { "" }
        xoTurn = "X"
        xoResult = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isConnect4) {
                            if (isArabic) "تحدي أربعة على التوالي" else "Connect 4 Arena"
                        } else {
                            if (isArabic) "ساحة XO أونلاين وAI" else "XO Online & AI"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onLeaveOnlineRoom()
                            onBack()
                        },
                        modifier = Modifier.testTag("arena_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { resetLocal() },
                        modifier = Modifier.testTag("arena_reset_button")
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == ArenaMode.VS_AI,
                    onClick = {
                        onLeaveOnlineRoom()
                        mode = ArenaMode.VS_AI
                        resetLocal()
                    },
                    label = { Text(if (isArabic) "ضد الذكاء الاصطناعي" else "vs AI (Offline)") },
                    modifier = Modifier.testTag("arena_mode_ai")
                )
                FilterChip(
                    selected = mode == ArenaMode.LOCAL_2P,
                    onClick = {
                        onLeaveOnlineRoom()
                        mode = ArenaMode.LOCAL_2P
                        resetLocal()
                    },
                    label = { Text(if (isArabic) "لاعبان محليًا" else "2 Players") },
                    modifier = Modifier.testTag("arena_mode_2p")
                )
                if (!isConnect4) {
                    FilterChip(
                        selected = mode == ArenaMode.ONLINE_ROOM,
                        onClick = { mode = ArenaMode.ONLINE_ROOM },
                        label = { Text(if (isArabic) "غرفة أونلاين" else "Online Room") },
                        modifier = Modifier.testTag("arena_mode_online")
                    )
                }
            }

            if (isConnect4) {
                val bannerText = when {
                    c4Result?.first == 1 -> if (isArabic) "فاز اللاعب الذهبي!" else "Gold Player Wins!"
                    c4Result?.first == 2 -> if (mode == ArenaMode.VS_AI) (if (isArabic) "فاز الذكاء الاصطناعي!" else "AI Wins!") else (if (isArabic) "فاز اللاعب السماوي!" else "Cyan Player Wins!")
                    c4Result?.first == 0 -> if (isArabic) "تعادل!" else "Draw!"
                    c4Turn == 1 -> if (isArabic) "دور القرص الذهبي" else "Gold Player's Turn"
                    else -> if (isArabic) "دور القرص السماوي" else "Cyan Player's Turn"
                }
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF102242)),
                        modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (row in 0 until ArenaLogic.C4_ROWS) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (col in 0 until ArenaLogic.C4_COLS) {
                                        val idx = row * ArenaLogic.C4_COLS + col
                                        val owner = c4Board[idx]
                                        val isWinCell = c4Result?.second?.contains(idx) == true
                                        val discColor = when (owner) {
                                            1 -> ZunGold
                                            2 -> ZunCyanBright
                                            else -> Color(0xFF070E1F)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(CircleShape)
                                                .background(discColor)
                                                .border(
                                                    width = if (isWinCell) 3.dp else 1.dp,
                                                    color = if (isWinCell) Color.White else Color(0xFF28436D),
                                                    shape = CircleShape
                                                )
                                                .clickable(enabled = c4Result == null) {
                                                    val dropped = ArenaLogic.dropConnect4Disc(c4Board, col, c4Turn) ?: return@clickable
                                                    c4Board = dropped.first
                                                    val res = ArenaLogic.checkConnect4Winner(c4Board)
                                                    c4Result = res
                                                    if (res != null) {
                                                        if (res.first == 1) onRecordWin(150)
                                                    } else if (mode == ArenaMode.VS_AI) {
                                                        val aiCol = ArenaLogic.bestConnect4Move(c4Board)
                                                        if (aiCol >= 0) {
                                                            ArenaLogic.dropConnect4Disc(c4Board, aiCol, 2)?.let { aiDrop ->
                                                                c4Board = aiDrop.first
                                                                c4Result = ArenaLogic.checkConnect4Winner(c4Board)
                                                            }
                                                        }
                                                    } else {
                                                        c4Turn = if (c4Turn == 1) 2 else 1
                                                    }
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (mode != ArenaMode.ONLINE_ROOM) {
                val statusMsg = when {
                    xoResult?.first == "X" -> if (isArabic) "فاز اللاعب X!" else "X Wins!"
                    xoResult?.first == "O" -> if (mode == ArenaMode.VS_AI) (if (isArabic) "فاز الذكاء الاصطناعي (O)!" else "AI (O) Wins!") else (if (isArabic) "فاز اللاعب O!" else "O Wins!")
                    xoResult?.first == "draw" -> if (isArabic) "تعادل!" else "Draw!"
                    xoTurn == "X" -> if (isArabic) "دور X" else "Turn: X"
                    else -> if (isArabic) "دور O" else "Turn: O"
                }

                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = statusMsg,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                XoBoardGrid(
                    board = xoBoard,
                    winCells = xoResult?.second.orEmpty(),
                    enabled = xoResult == null,
                    onTapCell = { idx ->
                        if (xoBoard[idx].isNotEmpty() || xoResult != null) return@XoBoardGrid
                        val next = xoBoard.toMutableList()
                        next[idx] = xoTurn
                        xoBoard = next
                        val res = ArenaLogic.checkXoWinner(xoBoard)
                        xoResult = res
                        if (res != null) {
                            if (res.first == "X") onRecordWin(100)
                        } else if (mode == ArenaMode.VS_AI) {
                            val aiIdx = ArenaLogic.bestXoMoveMinimax(xoBoard)
                            if (aiIdx in 0..8) {
                                val afterAi = xoBoard.toMutableList()
                                afterAi[aiIdx] = "O"
                                xoBoard = afterAi
                                xoResult = ArenaLogic.checkXoWinner(xoBoard)
                            }
                        } else {
                            xoTurn = if (xoTurn == "X") "O" else "X"
                        }
                    }
                )
            } else {
                // Online 6-digit Room UI
                if (!isOnline) {
                    Text(
                        text = if (isArabic) "الغرف الأونلاين تتطلب اتصالاً بالإنترنت. يمكنك اللعب ضد AI بدون إنترنت." else "Online rooms require internet. Switch to vs AI for offline play.",
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (authUser == null) {
                    Text(
                        text = if (isArabic) "سجّل الدخول بحساب Google للانضمام للغرف الأونلاين:" else "Sign in with Google to create or join 6-digit rooms:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = onSignInRequested, modifier = Modifier.testTag("arena_signin_button")) {
                        Text(if (isArabic) "تسجيل الدخول عبر Google" else "Sign in with Google")
                    }
                } else if (onlineRoom.roomCode.isEmpty()) {
                    Button(
                        onClick = onCreateOnlineRoom,
                        modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp).testTag("arena_create_room_btn")
                    ) {
                        Text(if (isArabic) "إنشاء غرفة جديدة (كود 6 أرقام)" else "Create Room (6-Digit Code)")
                    }
                    Row(
                        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = roomCodeInput,
                            onValueChange = { if (it.length <= 6) roomCodeInput = it.filter(Char::isDigit) },
                            label = { Text(if (isArabic) "كود الغرفة" else "6-Digit Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("arena_room_code_input")
                        )
                        Button(
                            onClick = { onJoinOnlineRoom(roomCodeInput) },
                            modifier = Modifier.height(54.dp).testTag("arena_join_room_btn")
                        ) {
                            Text(if (isArabic) "انضمام" else "Join")
                        }
                    }
                    if (!onlineRoom.errorMessage.isNullOrBlank()) {
                        Text(onlineRoom.errorMessage, color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = (if (isArabic) "كود الغرفة: " else "Room Code: ") + onlineRoom.roomCode,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    onlineRoom.winner == "draw" -> if (isArabic) "تعادل!" else "Draw!"
                                    onlineRoom.winner.isNotEmpty() -> (if (isArabic) "الفائز: " else "Winner: ") + onlineRoom.winner
                                    onlineRoom.status == "waiting" -> if (isArabic) "في انتظار دخول الخصم..." else "Waiting for opponent..."
                                    onlineRoom.turn == authUser.uid -> if (isArabic) "دورك الآن!" else "Your Turn!"
                                    else -> if (isArabic) "دور الخصم..." else "Opponent's Turn..."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    XoBoardGrid(
                        board = onlineRoom.board,
                        winCells = emptyList(),
                        enabled = onlineRoom.status == "playing" &&
                            onlineRoom.winner.isEmpty() &&
                            onlineRoom.turn == authUser.uid,
                        onTapCell = onPlayOnlineCell
                    )
                    OutlinedButton(onClick = onLeaveOnlineRoom) {
                        Text(if (isArabic) "مغادرة الغرفة" else "Leave Room")
                    }
                }
            }
        }
    }
}

@Composable
private fun XoBoardGrid(
    board: List<String>,
    winCells: List<Int>,
    enabled: Boolean,
    onTapCell: (Int) -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val mark = board[idx]
                        val isWin = idx in winCells
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (isWin) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    width = if (isWin) 2.dp else 1.dp,
                                    color = if (isWin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable(enabled = enabled && mark.isEmpty()) { onTapCell(idx) }
                                .testTag("xo_cell_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mark,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (mark == "X") ZunGold else ZunCyanBright
                            )
                        }
                    }
                }
            }
        }
    }
}
