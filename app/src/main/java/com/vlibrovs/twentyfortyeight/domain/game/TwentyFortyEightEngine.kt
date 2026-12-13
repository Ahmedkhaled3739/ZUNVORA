/*
 * Domain engine adapted from vlibrovs/2048 (Vladyslav Librovskyi, MIT License)
 */
package com.vlibrovs.twentyfortyeight.domain.game

import com.vlibrovs.twentyfortyeight.domain.game.controllers.scheme_controller.SizeFourSchemeController
import com.vlibrovs.twentyfortyeight.domain.game.model.Direction
import com.vlibrovs.twentyfortyeight.domain.game.model.TileData
import com.vlibrovs.twentyfortyeight.domain.game.model.game_state.SizeFourGameState
import kotlin.math.pow
import kotlin.random.Random

import kotlinx.serialization.Serializable

@Serializable
data class Board2048UiState(
    val cells: List<List<Int>> = List(4) { List(4) { 0 } },
    val score: Int = 0,
    val moves: Int = 0,
    val won: Boolean = false,
    val gameOver: Boolean = false
)

class TwentyFortyEightEngine {
    private val gameState = SizeFourGameState()
    private val schemeController = SizeFourSchemeController(gameState)
    private var score = 0
    private var moves = 0
    private var won = false

    init {
        reset()
    }

    fun restore(saved: Board2048UiState): Board2048UiState {
        if (saved.cells.size == 4 && saved.cells.all { it.size == 4 }) {
            val rows = schemeController.getRowScheme()
            for (r in 0 until 4) {
                for (c in 0 until 4) {
                    val v = saved.cells[r][c]
                    val lvl = if (v <= 0) null else Integer.numberOfTrailingZeros(v).coerceAtLeast(1)
                    rows[r][c].level.value = lvl
                    rows[r][c].positionX.value = c
                    rows[r][c].positionY.value = r
                    rows[r][c].justCreated.value = false
                }
            }
            score = saved.score
            moves = saved.moves
            won = saved.won
            return snapshot()
        }
        return reset()
    }

    fun reset(): Board2048UiState {
        gameState.forEachIndexed { index, tile ->
            tile.level.value = null
            tile.positionX.value = index % 4
            tile.positionY.value = index / 4
            tile.justCreated.value = false
        }
        score = 0
        moves = 0
        won = false
        spawnRandomTile()
        spawnRandomTile()
        return snapshot()
    }

    fun move(direction: Direction): Board2048UiState {
        if (direction == Direction.UNIT || isGameOver()) return snapshot()
        val moved = when (direction) {
            Direction.LEFT -> slideLines(schemeController.getRowScheme(), reverse = false, updatePosition = { row, idx, tile ->
                tile.positionY.value = row
                tile.positionX.value = idx
            })
            Direction.RIGHT -> slideLines(schemeController.getRowScheme(), reverse = true, updatePosition = { row, idx, tile ->
                tile.positionY.value = row
                tile.positionX.value = idx
            })
            Direction.UP -> slideLines(schemeController.getColumnScheme(), reverse = false, updatePosition = { col, idx, tile ->
                tile.positionX.value = col
                tile.positionY.value = idx
            })
            Direction.DOWN -> slideLines(schemeController.getColumnScheme(), reverse = true, updatePosition = { col, idx, tile ->
                tile.positionX.value = col
                tile.positionY.value = idx
            })
            Direction.UNIT -> false
        }

        if (moved) {
            moves++
            spawnRandomTile()
        }
        return snapshot()
    }

    private fun slideLines(
        lines: Array<Array<TileData>>,
        reverse: Boolean,
        updatePosition: (lineIndex: Int, slotIndex: Int, tile: TileData) -> Unit
    ): Boolean {
        var anyChanged = false
        for (lineIndex in 0 until 4) {
            val line = lines[lineIndex]
            val ordered = if (reverse) line.reversedArray() else line
            val oldLevels = ordered.map { it.level.value }

            val nonEmpty = ordered.mapNotNull { it.level.value }
            val merged = mutableListOf<Int>()
            var i = 0
            while (i < nonEmpty.size) {
                if (i + 1 < nonEmpty.size && nonEmpty[i] == nonEmpty[i + 1]) {
                    val nextLevel = nonEmpty[i] + 1
                    merged += nextLevel
                    score += 2.0.pow(nextLevel).toInt()
                    if (nextLevel >= 11) won = true
                    i += 2
                } else {
                    merged += nonEmpty[i]
                    i += 1
                }
            }
            while (merged.size < 4) merged += 0

            val newLevels = merged.map { if (it == 0) null else it }
            if (newLevels != oldLevels) anyChanged = true

            for (slot in 0 until 4) {
                val targetSlot = if (reverse) 3 - slot else slot
                val tile = line[targetSlot]
                tile.level.value = newLevels[slot]
                tile.justCreated.value = false
                updatePosition(lineIndex, targetSlot, tile)
            }
        }
        return anyChanged
    }

    private fun spawnRandomTile() {
        val emptyTiles = gameState.filter { it.level.value == null }
        if (emptyTiles.isEmpty()) return
        val chosen = emptyTiles[Random.nextInt(emptyTiles.size)]
        chosen.level.value = if (Random.nextFloat() < 0.9f) 1 else 2
        chosen.justCreated.value = true
    }

    private fun isGameOver(): Boolean {
        val rows = schemeController.getRowScheme()
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                val lvl = rows[r][c].level.value ?: return false
                if (c + 1 < 4 && rows[r][c + 1].level.value == lvl) return false
                if (r + 1 < 4 && rows[r + 1][c].level.value == lvl) return false
            }
        }
        return true
    }

    fun snapshot(): Board2048UiState {
        val rows = schemeController.getRowScheme()
        val matrix = List(4) { r ->
            List(4) { c ->
                val lvl = rows[r][c].level.value
                if (lvl == null) 0 else 2.0.pow(lvl).toInt()
            }
        }
        return Board2048UiState(
            cells = matrix,
            score = score,
            moves = moves,
            won = won,
            gameOver = isGameOver()
        )
    }
}
