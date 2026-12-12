package com.zunvora.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_games")
data class FavoriteGameEntity(
    @PrimaryKey val gameId: String,
    val addedAtEpochMs: Long
)

@Entity(tableName = "game_progress")
data class GameProgressEntity(
    @PrimaryKey val gameId: String,
    val bestScore: Int,
    val playCount: Int,
    val lastPlayedEpochMs: Long
)
