package com.zunvora.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zunvora.app.R
import com.zunvora.app.data.catalog.GameCategory
import com.zunvora.app.data.catalog.GameItem
import com.zunvora.app.ui.AppCopy
import com.zunvora.app.ui.GameCatalogSnapshot
import com.zunvora.app.ui.GameStatsSnapshot
import com.zunvora.app.ui.LocalZunvoraFeedback
import com.zunvora.app.ui.ZunvoraIcons
import com.zunvora.app.ui.theme.PokiNavyInk
import com.zunvora.app.ui.theme.PokiPlayGreen
import com.zunvora.app.ui.theme.PokiSkyTop
import com.zunvora.app.ui.theme.PokiYellow
import com.zunvora.app.ui.theme.ZunCyanBright
import com.zunvora.app.ui.theme.ZunGold

private val HeaderCardShape = RoundedCornerShape(22.dp)
private val HeaderLogoShape = RoundedCornerShape(14.dp)
private val HeaderLogoBorderBrush = Brush.linearGradient(listOf(PokiYellow, PokiSkyTop))
private val LangChipShape = RoundedCornerShape(999.dp)
private val SearchInputShape = RoundedCornerShape(16.dp)
private val CategoryPillShape = RoundedCornerShape(999.dp)
private val TileShape = RoundedCornerShape(20.dp)
private val HeroTileShape = RoundedCornerShape(24.dp)
private val PillShape = RoundedCornerShape(999.dp)
private val TileSurfaceColor = Color(0xFF0E2546)
private val TileScrimBrush = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color.Black.copy(alpha = 0.24f),
        0.45f to Color.Transparent,
        0.68f to Color(0xA805152B),
        1.0f to Color(0xEB041124)
    )
)
private val InfoBadgeBg = Color(0x99041124)
private val ScoreBadgeBg = Color(0xB8041124)
private val ScorePillBorder = BorderStroke(1.dp, PokiYellow.copy(alpha = 0.75f))

@Composable
fun GamesHomeScreen(
    copy: AppCopy,
    gamesSnapshot: GameCatalogSnapshot,
    statsSnapshot: GameStatsSnapshot,
    searchQuery: String,
    selectedCategory: GameCategory,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (GameCategory) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onLaunchGame: (GameItem) -> Unit
) {
    var searchExpanded by remember { mutableStateOf(searchQuery.isNotEmpty()) }
    val feedback = LocalZunvoraFeedback.current
    val games = gamesSnapshot.items
    val categories = remember { GameCategory.entries }
    val showHeroMosaic = selectedCategory == GameCategory.ALL && searchQuery.isBlank() && games.size >= 3

    Column(modifier = Modifier.fillMaxSize()) {
        // Floating Poki-style white top header card
        Surface(
            shape = HeaderCardShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(HeaderLogoShape)
                                .background(Color(0xFF0A1D3B))
                                .border(
                                    width = 2.dp,
                                    brush = HeaderLogoBorderBrush,
                                    shape = HeaderLogoShape
                                )
                                .padding(4.dp)
                                .testTag("header_logo"),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_zunvora_logo),
                                contentDescription = copy.appTitle,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = copy.appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface,
                                letterSpacing = 1.2.sp,
                                maxLines = 1
                            )
                            Text(
                                text = copy.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = LangChipShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(LangChipShape)
                                .clickable {
                                    feedback.tap()
                                    onToggleLanguage()
                                }
                                .testTag("header_language_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = ZunvoraIcons.Language,
                                    contentDescription = copy.languageSectionTitle,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (copy.isArabic) "EN" else "عربي",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (searchExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(42.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    feedback.tap()
                                    searchExpanded = !searchExpanded
                                    if (!searchExpanded && searchQuery.isNotEmpty()) {
                                        onSearchChange("")
                                    }
                                },
                                modifier = Modifier.testTag("header_search_toggle")
                            ) {
                                Icon(
                                    imageVector = if (searchExpanded) Icons.Filled.Close else Icons.Filled.Search,
                                    contentDescription = copy.searchToggle,
                                    tint = if (searchExpanded) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = searchExpanded) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(copy.searchPlaceholder) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = copy.closeLabel)
                                }
                            }
                        },
                        singleLine = true,
                        shape = SearchInputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input")
                    )
                }
            }
        }

        // Poki category pill strip floating over sky canvas
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) {
            items(
                items = categories,
                key = { it.name },
                contentType = { "category_chip" }
            ) { cat ->
                val selected = selectedCategory == cat
                Surface(
                    shape = CategoryPillShape,
                    color = if (selected) PokiYellow else MaterialTheme.colorScheme.surface,
                    shadowElevation = if (selected) 5.dp else 2.dp,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CategoryPillShape)
                        .clickable {
                            feedback.tap()
                            onSelectCategory(cat)
                        }
                        .testTag("filter_chip_${cat.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(categoryAccent(cat))
                        )
                        Text(
                            text = copy.categoryLabel(cat),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                            color = if (selected) PokiNavyInk else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (games.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = HeaderCardShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = copy.noResults,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                    )
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val horizontalPad = 12.dp
                val gridGap = 10.dp
                val columns = when {
                    maxWidth >= 820.dp -> 5
                    maxWidth >= 560.dp -> 4
                    else -> 3
                }
                val cellSize = ((maxWidth - horizontalPad * 2 - gridGap * (columns - 1)) / columns)
                    .coerceAtLeast(88.dp)
                val mosaicCount = if (showHeroMosaic) (1 + (columns - 2) * 2).coerceAtMost(games.size) else 0
                val gridGames = if (showHeroMosaic) games.drop(mosaicCount) else games

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = horizontalPad, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(gridGap),
                    verticalArrangement = Arrangement.spacedBy(gridGap)
                ) {
                    if (showHeroMosaic) {
                        item(
                            key = "poki_hero_mosaic",
                            span = { GridItemSpan(columns) },
                            contentType = { "hero_mosaic" }
                        ) {
                            PokiHeroMosaicSection(
                                games = games.take(mosaicCount),
                                columns = columns,
                                cellSize = cellSize,
                                gap = gridGap,
                                copy = copy,
                                statsSnapshot = statsSnapshot,
                                onOpenDetail = { id ->
                                    feedback.tap()
                                    onOpenDetail(id)
                                },
                                onPlay = { item ->
                                    feedback.action()
                                    onLaunchGame(item)
                                }
                            )
                        }
                    }

                    items(
                        items = gridGames,
                        key = { it.id },
                        contentType = { "game_tile" }
                    ) { game ->
                        val best = statsSnapshot.bestScores[game.id] ?: 0
                        val hasSavedState = game.id in statsSnapshot.savedIds
                        PokiSquareTile(
                            isArabic = copy.isArabic,
                            categoryText = copy.categoryLabel(game.category),
                            resumeText = copy.resumeLabel,
                            gameInfoDesc = copy.gameInfoLabel,
                            playNowDesc = copy.playNow,
                            game = game,
                            bestScore = best,
                            hasSavedState = hasSavedState,
                            isHero = false,
                            onOpenDetail = {
                                feedback.tap()
                                onOpenDetail(game.id)
                            },
                            onPlay = {
                                feedback.action()
                                onLaunchGame(game)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PokiHeroMosaicSection(
    games: List<GameItem>,
    columns: Int,
    cellSize: Dp,
    gap: Dp,
    copy: AppCopy,
    statsSnapshot: GameStatsSnapshot,
    onOpenDetail: (String) -> Unit,
    onPlay: (GameItem) -> Unit
) {
    val heroSize = cellSize * 2 + gap
    val heroGame = games.first()
    val sideGames = games.drop(1)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.Top
    ) {
        PokiSquareTile(
            isArabic = copy.isArabic,
            categoryText = copy.categoryLabel(heroGame.category),
            resumeText = copy.resumeLabel,
            gameInfoDesc = copy.gameInfoLabel,
            playNowDesc = copy.playNow,
            game = heroGame,
            bestScore = statsSnapshot.bestScores[heroGame.id] ?: 0,
            hasSavedState = heroGame.id in statsSnapshot.savedIds,
            isHero = true,
            onOpenDetail = { onOpenDetail(heroGame.id) },
            onPlay = { onPlay(heroGame) },
            modifier = Modifier
                .width(heroSize)
                .height(heroSize)
        )

        val sideColumns = (columns - 2).coerceAtLeast(1)
        for (colIdx in 0 until sideColumns) {
            val topIdx = colIdx * 2
            val bottomIdx = colIdx * 2 + 1
            Column(
                modifier = Modifier.width(cellSize),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                if (topIdx < sideGames.size) {
                    val g = sideGames[topIdx]
                    PokiSquareTile(
                        isArabic = copy.isArabic,
                        categoryText = copy.categoryLabel(g.category),
                        resumeText = copy.resumeLabel,
                        gameInfoDesc = copy.gameInfoLabel,
                        playNowDesc = copy.playNow,
                        game = g,
                        bestScore = statsSnapshot.bestScores[g.id] ?: 0,
                        hasSavedState = g.id in statsSnapshot.savedIds,
                        isHero = false,
                        onOpenDetail = { onOpenDetail(g.id) },
                        onPlay = { onPlay(g) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cellSize)
                    )
                }
                if (bottomIdx < sideGames.size) {
                    val g = sideGames[bottomIdx]
                    PokiSquareTile(
                        isArabic = copy.isArabic,
                        categoryText = copy.categoryLabel(g.category),
                        resumeText = copy.resumeLabel,
                        gameInfoDesc = copy.gameInfoLabel,
                        playNowDesc = copy.playNow,
                        game = g,
                        bestScore = statsSnapshot.bestScores[g.id] ?: 0,
                        hasSavedState = g.id in statsSnapshot.savedIds,
                        isHero = false,
                        onOpenDetail = { onOpenDetail(g.id) },
                        onPlay = { onPlay(g) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cellSize)
                    )
                }
            }
        }
    }
}

@Composable
private fun PokiSquareTile(
    isArabic: Boolean,
    categoryText: String,
    resumeText: String,
    gameInfoDesc: String,
    playNowDesc: String,
    game: GameItem,
    bestScore: Int,
    hasSavedState: Boolean,
    isHero: Boolean,
    onOpenDetail: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = if (isHero) HeroTileShape else TileShape
    Surface(
        shape = shape,
        color = TileSurfaceColor,
        shadowElevation = if (isHero) 7.dp else 4.dp,
        border = BorderStroke(if (isHero) 2.5.dp else 2.dp, Color.White),
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onPlay)
            .testTag("game_tile_${game.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = game.coverResId),
                contentDescription = game.title(isArabic),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TileScrimBrush)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(if (isHero) 10.dp else 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isHero) 40.dp else 32.dp)
                        .clip(CircleShape)
                        .background(InfoBadgeBg)
                        .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                        .clickable(onClick = onOpenDetail)
                        .testTag("tile_info_${game.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = gameInfoDesc,
                        tint = Color.White,
                        modifier = Modifier.size(if (isHero) 19.dp else 15.dp)
                    )
                }

                when {
                    hasSavedState -> {
                        Box(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(PokiYellow)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = resumeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PokiNavyInk,
                                maxLines = 1
                            )
                        }
                    }
                    bestScore > 0 -> {
                        Box(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(ScoreBadgeBg)
                                .border(ScorePillBorder, PillShape)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$bestScore",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ZunGold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(
                        horizontal = if (isHero) 12.dp else 8.dp,
                        vertical = if (isHero) 10.dp else 7.dp
                    ),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = game.title(isArabic),
                        style = if (isHero) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = if (isHero) 2 else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = categoryText,
                        style = MaterialTheme.typography.labelSmall,
                        color = ZunCyanBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isHero) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PokiPlayGreen)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = playNowDesc,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun categoryAccent(cat: GameCategory): Color = when (cat) {
    GameCategory.ALL -> PokiSkyTop
    GameCategory.ADVENTURE -> Color(0xFF8B5CF6)
    GameCategory.ARCADE -> Color(0xFFFF4D6D)
    GameCategory.PLATFORMER -> Color(0xFFF59E0B)
    GameCategory.RACING -> Color(0xFFEF4444)
    GameCategory.SPORTS -> Color(0xFF00C875)
    GameCategory.PUZZLE_BRAIN -> Color(0xFF06B6D4)
    GameCategory.BOARD -> Color(0xFF6366F1)
    GameCategory.CLASSIC -> Color(0xFF10B981)
}
