/*
 * Adapted from mukeshsolanki/snake-game-android (MIT License)
 */
package com.mukeshsolanki.snake

import kotlinx.serialization.Serializable

object SnakeBoardConfig {
    const val BOARD_SIZE = 16
}

@Serializable
enum class SnakeDirection(val dx: Int, val dy: Int) {
    RIGHT(1, 0),
    LEFT(-1, 0),
    UP(0, -1),
    DOWN(0, 1);

    fun isOpposite(other: SnakeDirection): Boolean =
        dx + other.dx == 0 && dy + other.dy == 0
}

@Serializable
data class GridPoint(val x: Int, val y: Int)

@Serializable
data class SnakeGameState(
    val food: GridPoint = GridPoint(11, 8),
    val snake: List<GridPoint> = listOf(GridPoint(7, 8), GridPoint(6, 8), GridPoint(5, 8)),
    val direction: SnakeDirection = SnakeDirection.RIGHT,
    val score: Int = 0,
    val isGameOver: Boolean = false
)

object SnakeEngine {
    fun step(state: SnakeGameState, requestedDir: SnakeDirection, wrapWalls: Boolean = false): SnakeGameState {
        if (state.isGameOver) return state
        val dir = if (state.direction.isOpposite(requestedDir)) state.direction else requestedDir
        val head = state.snake.first()
        var nextX = head.x + dir.dx
        var nextY = head.y + dir.dy
        if (wrapWalls) {
            nextX = (nextX + SnakeBoardConfig.BOARD_SIZE) % SnakeBoardConfig.BOARD_SIZE
            nextY = (nextY + SnakeBoardConfig.BOARD_SIZE) % SnakeBoardConfig.BOARD_SIZE
        } else if (nextX !in 0 until SnakeBoardConfig.BOARD_SIZE || nextY !in 0 until SnakeBoardConfig.BOARD_SIZE) {
            return state.copy(direction = dir, isGameOver = true)
        }
        val nextHead = GridPoint(nextX, nextY)
        val ateFood = nextHead == state.food
        val bodyToCheck = if (ateFood) state.snake else state.snake.dropLast(1)
        if (nextHead in bodyToCheck) {
            return state.copy(direction = dir, isGameOver = true)
        }

        val newSnake = buildList {
            add(nextHead)
            addAll(if (ateFood) state.snake else state.snake.dropLast(1))
        }
        val nextFood = if (ateFood) spawnFood(newSnake) else state.food
        return SnakeGameState(
            food = nextFood,
            snake = newSnake,
            direction = dir,
            score = if (ateFood) state.score + 10 else state.score,
            isGameOver = false
        )
    }

    private fun spawnFood(occupied: List<GridPoint>): GridPoint {
        val taken = occupied.toSet()
        val empty = buildList {
            for (y in 0 until SnakeBoardConfig.BOARD_SIZE) {
                for (x in 0 until SnakeBoardConfig.BOARD_SIZE) {
                    val p = GridPoint(x, y)
                    if (p !in taken) add(p)
                }
            }
        }
        return if (empty.isEmpty()) GridPoint(0, 0) else empty.random()
    }
}
