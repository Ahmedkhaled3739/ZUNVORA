/*
 * Adapted from vitaviva/compose-tetris (MIT License)
 */
package com.jetgame.tetris.logic

import kotlinx.serialization.Serializable
import kotlin.math.absoluteValue
import kotlin.math.min
import kotlin.random.Random

@Serializable
data class CellPos(val x: Int, val y: Int)

@Serializable
data class Spirit(
    val shape: List<CellPos> = emptyList(),
    val offsetX: Int = 0,
    val offsetY: Int = 0
) {
    val location: List<CellPos>
        get() = shape.map { CellPos(it.x + offsetX, it.y + offsetY) }

    fun moveBy(dx: Int, dy: Int): Spirit = copy(offsetX = offsetX + dx, offsetY = offsetY + dy)

    fun rotate(): Spirit = copy(shape = shape.map { CellPos(it.y, -it.x) })

    fun adjustOffset(cols: Int, rows: Int, adjustY: Boolean = true): Spirit {
        val locs = location
        val yOffset = if (adjustY) {
            (locs.minOfOrNull { it.y }?.takeIf { it < 0 }?.absoluteValue ?: 0) +
                (locs.maxOfOrNull { it.y }?.takeIf { it > rows - 1 }?.let { rows - it - 1 } ?: 0)
        } else 0
        val xOffset =
            (locs.minOfOrNull { it.x }?.takeIf { it < 0 }?.absoluteValue ?: 0) +
                (locs.maxOfOrNull { it.x }?.takeIf { it > cols - 1 }?.let { cols - it - 1 } ?: 0)
        return moveBy(xOffset, yOffset)
    }

    fun isValidInMatrix(bricks: List<CellPos>, cols: Int, rows: Int): Boolean {
        return location.none { pos ->
            pos.x < 0 || pos.x >= cols || pos.y >= rows ||
                bricks.any { it.x == pos.x && it.y == pos.y }
        }
    }

    companion object {
        val Empty = Spirit()
    }
}

private val SpiritTemplates = listOf(
    listOf(CellPos(1, -1), CellPos(1, 0), CellPos(0, 0), CellPos(0, 1)),  // Z
    listOf(CellPos(0, -1), CellPos(0, 0), CellPos(1, 0), CellPos(1, 1)),  // S
    listOf(CellPos(0, -1), CellPos(0, 0), CellPos(0, 1), CellPos(0, 2)),  // I
    listOf(CellPos(0, 1), CellPos(0, 0), CellPos(0, -1), CellPos(1, 0)),  // T
    listOf(CellPos(1, 0), CellPos(0, 0), CellPos(1, -1), CellPos(0, -1)), // O
    listOf(CellPos(0, -1), CellPos(1, -1), CellPos(1, 0), CellPos(1, 1)), // L
    listOf(CellPos(1, -1), CellPos(0, -1), CellPos(0, 0), CellPos(0, 1))  // J
)

@Serializable
enum class TetrisStatus {
    RUNNING,
    PAUSED,
    GAME_OVER
}

@Serializable
data class TetrisState(
    val cols: Int = 10,
    val rows: Int = 20,
    val bricks: List<CellPos> = emptyList(),
    val spirit: Spirit = randomSpirit(10),
    val spiritNext: Spirit = randomSpirit(10),
    val score: Int = 0,
    val lines: Int = 0,
    val status: TetrisStatus = TetrisStatus.RUNNING
) {
    val level: Int get() = min(10, 1 + lines / 10)
    val tickDelayMs: Long get() = (650L - (level - 1) * 55L).coerceAtLeast(140L)

    companion object {
        fun randomSpirit(cols: Int): Spirit {
            val tmpl = SpiritTemplates[Random.nextInt(SpiritTemplates.size)]
            return Spirit(tmpl, Random.nextInt(cols - 1), -1).adjustOffset(cols, 20, adjustY = false)
        }
    }
}

object TetrisEngine {
    fun newGame(): TetrisState = TetrisState(
        bricks = emptyList(),
        spirit = TetrisState.randomSpirit(10),
        spiritNext = TetrisState.randomSpirit(10),
        score = 0,
        lines = 0,
        status = TetrisStatus.RUNNING
    )

    fun move(state: TetrisState, dx: Int, dy: Int): TetrisState {
        if (state.status != TetrisStatus.RUNNING) return state
        val moved = state.spirit.moveBy(dx, dy)
        return if (moved.isValidInMatrix(state.bricks, state.cols, state.rows)) {
            state.copy(spirit = moved)
        } else {
            state
        }
    }

    fun rotate(state: TetrisState): TetrisState {
        if (state.status != TetrisStatus.RUNNING) return state
        val rotated = state.spirit.rotate().adjustOffset(state.cols, state.rows)
        return if (rotated.isValidInMatrix(state.bricks, state.cols, state.rows)) {
            state.copy(spirit = rotated)
        } else {
            state
        }
    }

    fun hardDrop(state: TetrisState): TetrisState {
        if (state.status != TetrisStatus.RUNNING) return state
        var step = 0
        while (state.spirit.moveBy(0, step + 1).isValidInMatrix(state.bricks, state.cols, state.rows)) {
            step++
        }
        return lockAndSpawn(state.copy(spirit = state.spirit.moveBy(0, step)))
    }

    fun tick(state: TetrisState): TetrisState {
        if (state.status != TetrisStatus.RUNNING) return state
        val down = state.spirit.moveBy(0, 1)
        if (down.isValidInMatrix(state.bricks, state.cols, state.rows)) {
            return state.copy(spirit = down)
        }
        return lockAndSpawn(state)
    }

    private fun lockAndSpawn(state: TetrisState): TetrisState {
        if (!state.spirit.isValidInMatrix(state.bricks, state.cols, state.rows) ||
            state.spirit.location.any { it.y < 0 }
        ) {
            return state.copy(status = TetrisStatus.GAME_OVER)
        }

        val combined = (state.bricks + state.spirit.location).distinct()
        val fullRows = (0 until state.rows).filter { r ->
            combined.count { it.y == r } >= state.cols
        }.toSet()

        val afterClear = if (fullRows.isEmpty()) {
            combined
        } else {
            combined.filterNot { it.y in fullRows }.map { pos ->
                val dropBy = fullRows.count { it > pos.y }
                pos.copy(y = pos.y + dropBy)
            }
        }

        val clearedCount = fullRows.size
        val lineBonus = when (clearedCount) {
            1 -> 100
            2 -> 300
            3 -> 700
            4 -> 1500
            else -> 0
        }
        val nextPiece = state.spiritNext
        val isOver = !nextPiece.isValidInMatrix(afterClear, state.cols, state.rows)
        return state.copy(
            bricks = afterClear,
            spirit = nextPiece,
            spiritNext = TetrisState.randomSpirit(state.cols),
            score = state.score + lineBonus + 12,
            lines = state.lines + clearedCount,
            status = if (isOver) TetrisStatus.GAME_OVER else TetrisStatus.RUNNING
        )
    }
}
