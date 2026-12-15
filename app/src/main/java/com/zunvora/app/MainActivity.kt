package com.zunvora.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.zunvora.app.data.catalog.GameCatalog
import com.zunvora.app.data.catalog.GameItem
import com.zunvora.app.data.catalog.GameLaunchTarget
import com.zunvora.app.games.AirHockeyActivity
import com.zunvora.app.games.AsteroidsActivity
import com.zunvora.app.games.CarGameActivity
import com.zunvora.app.games.CubocActivity
import com.zunvora.app.games.DarkMatterActivity
import com.zunvora.app.games.GigaGalActivity
import com.zunvora.app.games.InvadersActivity
import com.zunvora.app.games.MartianRunActivity
import com.zunvora.app.games.OmoGameActivity
import com.zunvora.app.games.PaxBritannicaActivity
import com.zunvora.app.games.QuillyGameActivity
import com.zunvora.app.games.SuperJumperActivity
import com.zunvora.app.games.UnluckyGameActivity
import com.zunvora.app.ui.LocalZunvoraFeedback
import com.zunvora.app.ui.ZunvoraIcons
import com.zunvora.app.ui.ZunvoraViewModel
import com.zunvora.app.ui.appCopy
import com.zunvora.app.ui.navigation.ZunvoraRoute
import com.zunvora.app.ui.rememberZunvoraFeedback
import com.zunvora.app.ui.screens.GameDetailScreen
import com.zunvora.app.ui.screens.GamesHomeScreen
import com.zunvora.app.ui.screens.SettingsScreen
import com.zunvora.app.ui.screens.games.Game2048Screen
import com.zunvora.app.ui.screens.games.MinesweeperScreen
import com.zunvora.app.ui.screens.games.SnakeScreen
import com.zunvora.app.ui.screens.games.SolitaireScreen
import com.zunvora.app.ui.screens.games.SudokuNovaScreen
import com.zunvora.app.ui.screens.games.TetrisScreen
import com.zunvora.app.ui.screens.games.WordleScreen
import com.zunvora.app.ui.theme.PokiSkyBottom
import com.zunvora.app.ui.theme.PokiSkyMid
import com.zunvora.app.ui.theme.PokiSkyTop
import com.zunvora.app.ui.theme.PokiYellow
import com.zunvora.app.ui.theme.ZunBgDark
import com.zunvora.app.ui.theme.ZunBgDarkBottom
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunGold
import com.zunvora.app.ui.theme.ZunvoraTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    companion object {
        private const val REQ_POST_NOTIFICATIONS = 4102
    }

    private val viewModel: ZunvoraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#009CFF")),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.parseColor("#0B2247")
            )
        )
        ZunvoraNotificationHelper.ensureChannel(applicationContext)
        initMessagingToken()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isArabic = settings.languageCode == "ar"
            val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            val feedback = rememberZunvoraFeedback(
                soundEnabled = settings.soundEnabled,
                vibrationEnabled = settings.vibrationEnabled
            )

            ZunvoraTheme(darkTheme = settings.darkMode) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides layoutDirection,
                    LocalZunvoraFeedback provides feedback
                ) {
                    ZunvoraNativeApp(
                        activity = this,
                        viewModel = viewModel,
                        isArabic = isArabic,
                        onReadyForNotifications = { requestNotificationsIfNeeded() }
                    )
                }
            }
        }
    }

    private fun initMessagingToken() {
        runCatching {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    if (!token.isNullOrBlank()) {
                        ZunvoraNotificationHelper.saveFcmToken(applicationContext, token)
                    }
                }
            }
        }
    }

    private fun requestNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQ_POST_NOTIFICATIONS
                )
            }
        }
    }
}

@Composable
private fun ZunvoraNativeApp(
    activity: ComponentActivity,
    viewModel: ZunvoraViewModel,
    isArabic: Boolean,
    onReadyForNotifications: () -> Unit
) {
    val navController = rememberNavController()
    val copy = remember(isArabic) { appCopy(isArabic) }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val savedStatesMap by viewModel.savedStatesMap.collectAsStateWithLifecycle()
    val statsSnapshot by viewModel.statsSnapshot.collectAsStateWithLifecycle()
    val filteredGamesSnapshot by viewModel.filteredGames.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(280)
        showSplash = false
        delay(350)
        onReadyForNotifications()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination
    val isTopTab = currentDest == null ||
        currentDest.hasRoute<ZunvoraRoute.Home>() ||
        currentDest.hasRoute<ZunvoraRoute.Settings>()

    if (currentDest?.hasRoute<ZunvoraRoute.Home>() == true) {
        BackHandler { showExitDialog = true }
    }

    fun launchGame(game: GameItem) {
        when (game.launchTarget) {
            GameLaunchTarget.QUILLY -> activity.startActivity(Intent(activity, QuillyGameActivity::class.java))
            GameLaunchTarget.UNLUCKY -> activity.startActivity(Intent(activity, UnluckyGameActivity::class.java))
            GameLaunchTarget.DARK_MATTER -> activity.startActivity(Intent(activity, DarkMatterActivity::class.java))
            GameLaunchTarget.GIGAGAL -> activity.startActivity(Intent(activity, GigaGalActivity::class.java))
            GameLaunchTarget.ASTEROIDS_RETRO -> activity.startActivity(Intent(activity, AsteroidsActivity::class.java))
            GameLaunchTarget.CUBOC -> activity.startActivity(Intent(activity, CubocActivity::class.java))
            GameLaunchTarget.PAX_BRITANNICA -> activity.startActivity(Intent(activity, PaxBritannicaActivity::class.java))
            GameLaunchTarget.OMO_NEON -> activity.startActivity(Intent(activity, OmoGameActivity::class.java))
            GameLaunchTarget.CAR_GAME -> activity.startActivity(Intent(activity, CarGameActivity::class.java))
            GameLaunchTarget.MARTIAN_RUN -> activity.startActivity(Intent(activity, MartianRunActivity::class.java))
            GameLaunchTarget.SUPER_JUMPER -> activity.startActivity(Intent(activity, SuperJumperActivity::class.java))
            GameLaunchTarget.INVADERS -> activity.startActivity(Intent(activity, InvadersActivity::class.java))
            GameLaunchTarget.AIR_HOCKEY -> activity.startActivity(Intent(activity, AirHockeyActivity::class.java))
            GameLaunchTarget.GAME_2048 -> {
                viewModel.recordPlay("game_2048")
                navController.navigate(ZunvoraRoute.Play2048)
            }
            GameLaunchTarget.MINESWEEPER -> {
                viewModel.recordPlay("minesweeper")
                navController.navigate(ZunvoraRoute.PlayMinesweeper)
            }
            GameLaunchTarget.SUDOKU_NOVA -> {
                viewModel.recordPlay("sudoku_nova")
                navController.navigate(ZunvoraRoute.PlaySudoku)
            }
            GameLaunchTarget.TETRIS -> {
                viewModel.recordPlay("tetris_drop")
                navController.navigate(ZunvoraRoute.PlayTetris)
            }
            GameLaunchTarget.SNAKE -> {
                viewModel.recordPlay("classic_snake")
                navController.navigate(ZunvoraRoute.PlaySnake)
            }
            GameLaunchTarget.SOLITAIRE -> {
                viewModel.recordPlay("klondike_solitaire")
                navController.navigate(ZunvoraRoute.PlaySolitaire)
            }
            GameLaunchTarget.WORDLE -> {
                viewModel.recordPlay("wordle_classic")
                navController.navigate(ZunvoraRoute.PlayWordle)
            }
        }
    }

    val bgBrush = remember(settings.darkMode) {
        if (settings.darkMode) {
            Brush.verticalGradient(listOf(ZunBgDark, ZunBgDarkBottom))
        } else {
            Brush.verticalGradient(listOf(PokiSkyTop, PokiSkyMid, PokiSkyBottom))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp && isTopTab

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0),
                bottomBar = {
                    if (isTopTab && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            NavigationBarItem(
                                selected = currentDest?.hasRoute<ZunvoraRoute.Home>() != false,
                                onClick = {
                                    navController.navigate(ZunvoraRoute.Home) {
                                        popUpTo<ZunvoraRoute.Home> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(ZunvoraIcons.Games, contentDescription = copy.tabGames) },
                                label = { Text(copy.tabGames) },
                                modifier = Modifier.testTag("nav_home")
                            )
                            NavigationBarItem(
                                selected = currentDest?.hasRoute<ZunvoraRoute.Settings>() == true,
                                onClick = {
                                    navController.navigate(ZunvoraRoute.Settings) {
                                        popUpTo<ZunvoraRoute.Home> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(Icons.Filled.Settings, contentDescription = copy.tabSettings) },
                                label = { Text(copy.tabSettings) },
                                modifier = Modifier.testTag("nav_settings")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    if (useRail) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            NavigationRailItem(
                                selected = currentDest?.hasRoute<ZunvoraRoute.Home>() != false,
                                onClick = {
                                    navController.navigate(ZunvoraRoute.Home) {
                                        popUpTo<ZunvoraRoute.Home> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(ZunvoraIcons.Games, contentDescription = copy.tabGames) },
                                label = { Text(copy.tabGames) }
                            )
                            NavigationRailItem(
                                selected = currentDest?.hasRoute<ZunvoraRoute.Settings>() == true,
                                onClick = {
                                    navController.navigate(ZunvoraRoute.Settings) {
                                        popUpTo<ZunvoraRoute.Home> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(Icons.Filled.Settings, contentDescription = copy.tabSettings) },
                                label = { Text(copy.tabSettings) }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = ZunvoraRoute.Home,
                            modifier = Modifier.widthIn(max = 960.dp).fillMaxSize()
                        ) {
                            composable<ZunvoraRoute.Home> {
                                GamesHomeScreen(
                                    copy = copy,
                                    gamesSnapshot = filteredGamesSnapshot,
                                    statsSnapshot = statsSnapshot,
                                    searchQuery = searchQuery,
                                    selectedCategory = selectedCategory,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onSelectCategory = viewModel::selectCategory,
                                    onToggleLanguage = {
                                        viewModel.setLanguage(if (isArabic) "en" else "ar")
                                    },
                                    onOpenDetail = { id -> navController.navigate(ZunvoraRoute.GameDetail(id)) },
                                    onLaunchGame = { game -> launchGame(game) }
                                )
                            }

                            composable<ZunvoraRoute.Settings> {
                                SettingsScreen(
                                    copy = copy,
                                    settings = settings,
                                    onToggleSound = viewModel::setSoundEnabled,
                                    onToggleVibration = viewModel::setVibrationEnabled,
                                    onToggleDarkMode = viewModel::setDarkMode,
                                    onSelectLanguage = viewModel::setLanguage,
                                    onToggleFcm = viewModel::setFcmEnabled
                                )
                            }

                            composable<ZunvoraRoute.GameDetail> { entry ->
                                val detail = entry.toRoute<ZunvoraRoute.GameDetail>()
                                val game = GameCatalog.byId(detail.gameId)
                                if (game != null) {
                                    GameDetailScreen(
                                        copy = copy,
                                        game = game,
                                        progress = progressMap[game.id],
                                        savedState = savedStatesMap[game.id],
                                        onBack = { navController.popBackStack() },
                                        onLaunch = { launchGame(game) }
                                    )
                                }
                            }

                            composable<ZunvoraRoute.Play2048> {
                                Game2048Screen(
                                    isArabic = isArabic,
                                    bestScore = progressMap["game_2048"]?.bestScore ?: 0,
                                    savedStateJson = savedStatesMap["game_2048"]?.stateJson,
                                    onSaveState = { json, summary ->
                                        viewModel.saveGameState("game_2048", json, summary)
                                    },
                                    onScoreUpdate = { score ->
                                        viewModel.recordPlay("game_2048", score, incrementPlayCount = false)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<ZunvoraRoute.PlayMinesweeper> {
                                MinesweeperScreen(
                                    isArabic = isArabic,
                                    savedStateJson = savedStatesMap["minesweeper"]?.stateJson,
                                    onSaveState = { json, summary ->
                                        viewModel.saveGameState("minesweeper", json, summary)
                                    },
                                    onWin = { score ->
                                        viewModel.recordPlay("minesweeper", score, incrementPlayCount = false)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<ZunvoraRoute.PlaySudoku> {
                                SudokuNovaScreen(
                                    isArabic = isArabic,
                                    savedStateJson = savedStatesMap["sudoku_nova"]?.stateJson,
                                    onSaveState = { json, summary ->
                                        viewModel.saveGameState("sudoku_nova", json, summary)
                                    },
                                    onWin = { score ->
                                        viewModel.recordPlay("sudoku_nova", score, incrementPlayCount = false)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<ZunvoraRoute.PlayTetris> {
                                TetrisScreen(
                                    isArabic = isArabic,
                                    bestScore = progressMap["tetris_drop"]?.bestScore ?: 0,
                                    savedStateJson = savedStatesMap["tetris_drop"]?.stateJson,
                                    onSaveState = { json, summary ->
                                        viewModel.saveGameState("tetris_drop", json, summary)
                                    },
                                    onScoreUpdate = { score ->
                                        viewModel.recordPlay("tetris_drop", score, incrementPlayCount = false)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<ZunvoraRoute.PlaySnake> {
                                SnakeScreen(
                                    isArabic = isArabic,
                                    bestScore = progressMap["classic_snake"]?.bestScore ?: 0,
                                    savedStateJson = savedStatesMap["classic_snake"]?.stateJson,
                                    onSaveState = { json, summary ->
                                        viewModel.saveGameState("classic_snake", json, summary)
                                    },
                                    onScoreUpdate = { score ->
                                        viewModel.recordPlay("classic_snake", score, incrementPlayCount = false)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<ZunvoraRoute.PlaySolitaire> {
                                SolitaireScreen(
                                    isArabic = isArabic,
                                    savedStateJson = savedStatesMap["klondike_solitaire"]?.stateJson,
                                    onSaveState = { json, summary ->
                                        viewModel.saveGameState("klondike_solitaire", json, summary)
                                    },
                                    onWin = { score ->
                                        viewModel.recordPlay("klondike_solitaire", score, incrementPlayCount = false)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<ZunvoraRoute.PlayWordle> {
                                WordleScreen(
                                    isArabic = isArabic,
                                    savedStateJson = savedStatesMap["wordle_classic"]?.stateJson,
                                    onSaveState = { json, summary ->
                                        viewModel.saveGameState("wordle_classic", json, summary)
                                    },
                                    onWin = { score ->
                                        viewModel.recordPlay("wordle_classic", score, incrementPlayCount = false)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut()
        ) {
            ZunvoraNativeSplash(subtitle = copy.subtitle)
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(copy.exitTitle) },
            text = { Text(copy.exitMessage) },
            confirmButton = {
                Button(onClick = {
                    showExitDialog = false
                    activity.finish()
                }) {
                    Text(copy.exitConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(copy.exitCancel)
                }
            }
        )
    }
}

@Composable
private fun ZunvoraNativeSplash(subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(PokiSkyTop, PokiSkyMid, PokiSkyBottom))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(listOf(PokiYellow, Color.White)),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_zunvora_logo),
                    contentDescription = "ZUNVORA",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = "ZUNVORA",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )
            Text(
                text = subtitle,
                color = PokiYellow,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
