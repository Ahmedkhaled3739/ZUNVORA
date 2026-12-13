package com.zunvora.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zunvora.app.data.catalog.GameCatalog
import com.zunvora.app.data.catalog.GameItem
import com.zunvora.app.data.local.GameProgressEntity
import com.zunvora.app.data.local.SavedGameStateEntity
import com.zunvora.app.ui.AppCopy

@Composable
fun FavoritesScreen(
    copy: AppCopy,
    favoriteIds: Set<String>,
    progressMap: Map<String, GameProgressEntity>,
    savedStatesMap: Map<String, SavedGameStateEntity> = emptyMap(),
    onToggleFavorite: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onLaunchGame: (GameItem) -> Unit,
    onBrowseGames: () -> Unit
) {
    val favoriteGames = GameCatalog.allGames.filter { it.id in favoriteIds }
    val recentProgress = progressMap.values
        .sortedByDescending { it.lastPlayedEpochMs }
        .mapNotNull { entity -> GameCatalog.byId(entity.gameId)?.let { it to entity } }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = copy.tabFavorites,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (favoriteGames.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = copy.favoritesEmptyTitle,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = copy.favoritesEmptySubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onBrowseGames,
                            modifier = Modifier.testTag("favorites_browse_button")
                        ) {
                            Text(copy.browseGames)
                        }
                    }
                }
            }
        } else {
            items(favoriteGames, key = { "fav_${it.id}" }) { game ->
                SquareGameTile(
                    copy = copy,
                    game = game,
                    isFavorite = true,
                    hasSavedState = game.id in savedStatesMap,
                    onToggleFavorite = { onToggleFavorite(game.id) },
                    onOpenDetail = { onOpenDetail(game.id) },
                    onPlay = { onLaunchGame(game) }
                )
            }
        }

        if (recentProgress.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = copy.recentTitle,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(recentProgress, key = { "prog_${it.first.id}" }, span = { GridItemSpan(maxLineSpan) }) { (game, prog) ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = game.title(copy.isArabic),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${copy.playsCountLabel}: ${prog.playCount}  •  ${copy.bestScoreLabel}: ${prog.bestScore}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            val savedSummary = savedStatesMap[game.id]?.summaryLabel
                            if (!savedSummary.isNullOrBlank()) {
                                Text(
                                    text = "${copy.savedProgressTitle}: $savedSummary",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
