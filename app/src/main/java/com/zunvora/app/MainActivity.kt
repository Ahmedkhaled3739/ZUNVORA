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
import androidx.compose.animation.fadeIn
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Games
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
import com.zunvora.app.games.CarGameActivity
import com.zunvora.app.games.InvadersActivity
import com.zunvora.app.games.MartianRunActivity
import com.zunvora.app.games.QuillyGameActivity
import com.zunvora.app.games.SuperJumperActivity
import com.zunvora.app.ui.ZunvoraViewModel
import com.zunvora.app.ui.appCopy
import com.zunvora.app.ui.navigation.ZunvoraRoute
import com.zunvora.app.ui.screens.FavoritesScreen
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
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#070B14")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#070B14"))
        )
        setupNotifications()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isArabic = settings.languageCode == "ar"
            val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

            ZunvoraTheme(darkTheme = settings.darkMode) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    ZunvoraNativeApp(
                        activity = this,
                        viewModel = viewModel,
                        isArabic = isArabic
                    )
                }
            }
        }
    }

    private fun setupNotifications() {
        ZunvoraNotificationHelper.ensureChannel(applicationContext)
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
}

@Composable
private fun ZunvoraNativeApp(
    activity: ComponentActivity,
    viewModel: ZunvoraViewModel,
    isArabic: Boolean
) {
    val navController = rememberNavController()
    val copy = remember(isArabic) { appCopy(isArabic) }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val favorites by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val savedStatesMap by viewModel.savedStatesMap.collectAsStateWithLifecycle()
    val filteredGames by viewModel.filteredGames.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(800)
        showSplash = false
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination
    val isTopTab = currentDest == null ||
        currentDest.hasRoute<ZunvoraRoute.Home>() ||
        currentDest.hasRoute<ZunvoraRoute.Favorites>() ||
        currentDest.hasRoute<ZunvoraRoute.Settings>()

    if (currentDest?.hasRoute<ZunvoraRoute.Home>() == true) {
        BackHandler { showExitDialog = true }
    }

    fun launchGame(game: GameItem) {
        when (game.launchTarget) {
            GameLaunchTarget.QUILLY -> activity.startActivity(Intent(activity, QuillyGameActivity::class.java))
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp && isTopTab

            Scaffold(
                contentWindowInsets = WindowInsets(0),
                bottomBar = {
                    if (isTopTab && !useRail) {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentDest?.hasRoute<ZunvoraRoute.Home>() != false,
                                onClick = {
                                    navController.navigate(ZunvoraRoute.Home) {
                                        popUpTo<ZunvoraRoute.Home> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(Icons.Filled.Games, contentDescription = copy.tabGames) },
                                label = { Text(copy.tabGames) },
                                modifier = Modifier.testTag("nav_home")
                            )
                            NavigationBarItem(
                                selected = currentDest?.hasRoute<ZunvoraRoute.Favorites>() == true,
                                onClick = {
                                    navController.navigate(ZunvoraRoute.Favorites) {
                                        popUpTo<ZunvoraRoute.Home> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(Icons.Filled.Favorite, contentDescription = copy.tabFavorites) },
                                label = { Text(copy.tabFavorites) },
                                modifier = Modifier.testTag("nav_favorites")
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
                                icon = { Icon(Icons.Filled.Games, contentDescription = copy.tabGames) },
                                label = { Text(copy.tabGames) }
                            )
                            NavigationRailItem(
                                selected = currentDest?.hasRoute<ZunvoraRoute.Favorites>() == true,
                                onClick = {
                                    navController.navigate(ZunvoraRoute.Favorites) {
                                        popUpTo<ZunvoraRoute.Home> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(Icons.Filled.Favorite, contentDescription = copy.tabFavorites) },
                                label = { Text(copy.tabFavorites) }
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
                                    games = filteredGames,
                                    searchQuery = searchQuery,
                                    selectedCategory = selectedCategory,
                                    favoriteIds = favorites,
                                    savedStatesMap = savedStatesMap,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onSelectCategory = viewModel::selectCategory,
                                    onToggleLanguage = {
                                        viewModel.setLanguage(if (isArabic) "en" else "ar")
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onOpenDetail = { id -> navController.navigate(ZunvoraRoute.GameDetail(id)) },
                                    onLaunchGame = { game -> launchGame(game) }
                                )
                            }

                            composable<ZunvoraRoute.Favorites> {
                                FavoritesScreen(
                                    copy = copy,
                                    favoriteIds = favorites,
                                    progressMap = progressMap,
                                    savedStatesMap = savedStatesMap,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onOpenDetail = { id -> navController.navigate(ZunvoraRoute.GameDetail(id)) },
                                    onLaunchGame = { game -> launchGame(game) },
                                    onBrowseGames = {
                                        navController.navigate(ZunvoraRoute.Home) {
                                            popUpTo<ZunvoraRoute.Home> { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }

                            composable<ZunvoraRoute.Settings> {
                                SettingsScreen(
                                    copy = copy,
                                    settings = settings,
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
                                        isFavorite = game.id in favorites,
                                        progress = progressMap[game.id],
                                        savedState = savedStatesMap[game.id],
                                        onBack = { navController.popBackStack() },
                                        onToggleFavorite = { viewModel.toggleFavorite(game.id) },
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
            enter = fadeIn(),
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
            .background(Color(0xFF010A19)),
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
                    .background(Color(0xFF0F172A))
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(ZunGold, ZunCyanBright)),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(10.dp),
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
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )
            Text(
                text = subtitle,
                color = ZunCyanBright,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
