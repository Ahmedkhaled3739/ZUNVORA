package com.zunvora.app.games.arena

import kotlin.random.Random

object ArenaLogic {
    private val xoLines = arrayOf(
        intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
    )

    fun checkXoWinner(board: List<String>): Pair<String, List<Int>>? {
        for (line in xoLines) {
            val a = board.getOrNull(line[0]).orEmpty()
            if (a.isNotEmpty() && a == board.getOrNull(line[1]) && a == board.getOrNull(line[2])) {
                return a to line.toList()
            }
        }
        return if (board.all { it.isNotEmpty() }) "draw" to emptyList() else null
    }

    fun bestXoMoveMinimax(board: List<String>, aiMark: String = "O", humanMark: String = "X"): Int {
        val empty = board.indices.filter { board[it].isEmpty() }
        if (empty.isEmpty()) return -1
        if (empty.size == 9) return 4

        var bestScore = Int.MIN_VALUE
        var bestIndex = empty.first()
        val mutable = board.toMutableList()
        for (idx in empty) {
            mutable[idx] = aiMark
            val score = minimax(mutable, isMaximizing = false, depth = 0, aiMark = aiMark, humanMark = humanMark)
            mutable[idx] = ""
            if (score > bestScore) {
                bestScore = score
                bestIndex = idx
            }
        }
        return bestIndex
    }

    private fun minimax(
        board: MutableList<String>,
        isMaximizing: Boolean,
        depth: Int,
        aiMark: String,
        humanMark: String
    ): Int {
        val result = checkXoWinner(board)?.first
        if (result == aiMark) return 10 - depth
        if (result == humanMark) return depth - 10
        if (result == "draw") return 0

        val empty = board.indices.filter { board[it].isEmpty() }
        return if (isMaximizing) {
            var best = Int.MIN_VALUE
            for (idx in empty) {
                board[idx] = aiMark
                best = maxOf(best, minimax(board, false, depth + 1, aiMark, humanMark))
                board[idx] = ""
            }
            best
        } else {
            var best = Int.MAX_VALUE
            for (idx in empty) {
                board[idx] = humanMark
                best = minOf(best, minimax(board, true, depth + 1, aiMark, humanMark))
                board[idx] = ""
            }
            best
        }
    }

    const val C4_ROWS = 6
    const val C4_COLS = 7

    fun emptyConnect4Board(): List<Int> = List(C4_ROWS * C4_COLS) { 0 }

    fun dropConnect4Disc(board: List<Int>, col: Int, player: Int): Pair<List<Int>, Int>? {
        if (col !in 0 until C4_COLS) return null
        for (row in (C4_ROWS - 1) downTo 0) {
            val idx = row * C4_COLS + col
            if (board[idx] == 0) {
                val updated = board.toMutableList()
                updated[idx] = player
                return updated to idx
            }
        }
        return null
    }

    fun checkConnect4Winner(board: List<Int>): Pair<Int, List<Int>>? {
        val dirs = arrayOf(
            0 to 1,
            1 to 0,
            1 to 1,
            1 to -1
        )
        for (r in 0 until C4_ROWS) {
            for (c in 0 until C4_COLS) {
                val player = board[r * C4_COLS + c]
                if (player == 0) continue
                for ((dr, dc) in dirs) {
                    val cells = ArrayList<Int>(4)
                    var valid = true
                    for (step in 0 until 4) {
                        val nr = r + dr * step
                        val nc = c + dc * step
                        if (nr !in 0 until C4_ROWS || nc !in 0 until C4_COLS) {
                            valid = false
                            break
                        }
                        val cellIdx = nr * C4_COLS + nc
                        if (board[cellIdx] != player) {
                            valid = false
                            break
                        }
                        cells += cellIdx
                    }
                    if (valid) return player to cells
                }
            }
        }
        return if (board.none { it == 0 }) 0 to emptyList() else null
    }

    fun bestConnect4Move(board: List<Int>, aiPlayer: Int = 2, humanPlayer: Int = 1): Int {
        val validCols = (0 until C4_COLS).filter { col -> board[col] == 0 }
        if (validCols.isEmpty()) return -1

        // 1. Immediate win
        for (col in validCols) {
            val next = dropConnect4Disc(board, col, aiPlayer)?.first ?: continue
            if (checkConnect4Winner(next)?.first == aiPlayer) return col
        }
        // 2. Immediate block
        for (col in validCols) {
            val next = dropConnect4Disc(board, col, humanPlayer)?.first ?: continue
            if (checkConnect4Winner(next)?.first == humanPlayer) return col
        }
        // 3. Center preference with light variety
        val ordered = listOf(3, 2, 4, 1, 5, 0, 6).filter { it in validCols }
        return ordered.take(2).random(Random)
    }
}
