package com.zunvora.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameLibraryDao {
    @Query("SELECT * FROM favorite_games ORDER BY addedAtEpochMs DESC")
    fun observeFavorites(): Flow<List<FavoriteGameEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_games WHERE gameId = :gameId)")
    suspend fun isFavorite(gameId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(entity: FavoriteGameEntity)

    @Query("DELETE FROM favorite_games WHERE gameId = :gameId")
    suspend fun deleteFavorite(gameId: String)

    @Query("SELECT * FROM game_progress ORDER BY lastPlayedEpochMs DESC")
    fun observeAllProgress(): Flow<List<GameProgressEntity>>

    @Query("SELECT * FROM game_progress WHERE gameId = :gameId")
    suspend fun getProgress(gameId: String): GameProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: GameProgressEntity)

    @Query("SELECT * FROM saved_game_states ORDER BY updatedAtEpochMs DESC")
    fun observeAllSavedStates(): Flow<List<SavedGameStateEntity>>

    @Query("SELECT * FROM saved_game_states WHERE gameId = :gameId")
    suspend fun getSavedState(gameId: String): SavedGameStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedState(entity: SavedGameStateEntity)

    @Query("DELETE FROM saved_game_states WHERE gameId = :gameId")
    suspend fun deleteSavedState(gameId: String)
}
