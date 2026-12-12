package com.zunvora.app.data.local

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class GameProgressRepository(private val dao: GameLibraryDao) {
    val favorites: Flow<List<FavoriteGameEntity>> = dao.observeFavorites()
    val progress: Flow<List<GameProgressEntity>> = dao.observeAllProgress()

    suspend fun toggleFavorite(gameId: String) {
        if (dao.isFavorite(gameId)) {
            dao.deleteFavorite(gameId)
        } else {
            dao.insertFavorite(
                FavoriteGameEntity(
                    gameId = gameId,
                    addedAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun recordSession(gameId: String, score: Int = 0) {
        val existing = dao.getProgress(gameId)
        val updated = GameProgressEntity(
            gameId = gameId,
            bestScore = maxOf(existing?.bestScore ?: 0, score),
            playCount = (existing?.playCount ?: 0) + 1,
            lastPlayedEpochMs = System.currentTimeMillis()
        )
        dao.upsertProgress(updated)
    }

    companion object {
        private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun recordPlayAsync(context: Context, gameId: String, score: Int = 0) {
            val appCtx = context.applicationContext
            ioScope.launch {
                runCatching {
                    val repo = GameProgressRepository(AppDatabase.getInstance(appCtx).gameLibraryDao())
                    repo.recordSession(gameId, score)
                }
            }
        }
    }
}
