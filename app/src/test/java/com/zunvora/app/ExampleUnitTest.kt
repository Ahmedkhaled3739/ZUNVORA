package com.zunvora.app

import com.arkivanov.minesweeper.game.GameStatus
import com.arkivanov.minesweeper.game.MinesweeperEngine
import com.arkivanov.minesweeper.game.MinesweeperIntent
import com.arkivanov.minesweeper.game.by
import com.arkivanov.minesweeper.game.isMine
import com.arkivanov.minesweeper.game.isOpen
import com.sanskar.sudokunova.engine.Difficulty
import com.sanskar.sudokunova.engine.SudokuGenerator
import com.sanskar.sudokunova.engine.SudokuSolver
import com.vlibrovs.twentyfortyeight.domain.game.TwentyFortyEightEngine
import com.vlibrovs.twentyfortyeight.domain.game.model.Direction
import com.zunvora.app.data.catalog.GameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun catalog_hasUniqueIdsAllCategoriesAndCovers() {
        val games = GameCatalog.allGames
        val ids = games.map { it.id }
        assertEquals(20, ids.size)
        assertEquals(ids.size, ids.toSet().size)

        val categoriesPresent = games.map { it.category }.toSet()
        val expectedCategories = com.zunvora.app.data.catalog.GameCategory.entries
            .filter { it != com.zunvora.app.data.catalog.GameCategory.ALL }
            .toSet()
        assertEquals(expectedCategories, categoriesPresent)

        games.forEach { game ->
            assertTrue("Empty EN title for ${game.id}", game.titleEn.isNotBlank())
            assertTrue("Empty AR title for ${game.id}", game.titleAr.isNotBlank())
            assertTrue("Empty license for ${game.id}", game.licenseNotice.isNotBlank())
            assertTrue("Zero cover res for ${game.id}", game.coverResId != 0)
        }
    }

    @Test
    fun engine2048_initializesWithTwoTilesAndRestoresState() {
        val engine = TwentyFortyEightEngine()
        val initial = engine.snapshot()
        val nonZeroCount = initial.cells.flatten().count { it > 0 }
        assertEquals(2, nonZeroCount)

        val afterLeft = engine.move(Direction.LEFT)
        val afterRight = engine.move(Direction.RIGHT)
        assertTrue(afterLeft.cells.flatten().sum() >= initial.cells.flatten().sum())
        assertTrue(afterRight.cells.flatten().sum() >= 4)

        val restoredEngine = TwentyFortyEightEngine()
        restoredEngine.restore(afterRight)
        assertEquals(afterRight, restoredEngine.snapshot())
    }

    @Test
    fun minesweeper_firstTapNeverHitsMineAndStartsGame() {
        var state = MinesweeperEngine.newGameState(width = 9, height = 9, maxMines = 10)
        assertEquals(GameStatus.INITIALIZED, state.gameStatus)

        state = MinesweeperEngine.reduce(state, MinesweeperIntent.PressCell(4, 4))
        state = MinesweeperEngine.reduce(state, MinesweeperIntent.ReleaseCells(4, 4))

        assertTrue(state.gameStatus == GameStatus.STARTED || state.gameStatus == GameStatus.WIN)
        assertTrue(state.grid.getValue(4 by 4).status.isOpen)
        assertNull(state.grid.getValue(4 by 4).value.let { if (it.isMine) it else null })
    }

    @Test
    fun sudokuNova_generatesUniquelySolvableBoard() {
        val generator = SudokuGenerator()
        val generated = generator.generate(Difficulty.EASY, seed = 42L)
        val solver = SudokuSolver()
        assertTrue(solver.hasUniqueSolution(generated.puzzle))
        assertEquals(81, generated.solution.toIntArray().size)
        assertTrue(generated.solution.isComplete)
        assertTrue(generated.solution.toIntArray().all { it in 1..9 })
    }

    @Test
    fun newGamesEngines_initializeCleanly() {
        val tetris = com.jetgame.tetris.logic.TetrisEngine.newGame()
        assertEquals(com.jetgame.tetris.logic.TetrisStatus.RUNNING, tetris.status)

        val snake = com.mukeshsolanki.snake.SnakeEngine.step(
            com.mukeshsolanki.snake.SnakeGameState(),
            com.mukeshsolanki.snake.SnakeDirection.RIGHT
        )
        assertTrue(snake.snake.isNotEmpty())

        val solitaire = org.arhan.solitaire.game.GameLogic.createInitialGameState()
        assertEquals(7, solitaire.tableau.size)
        assertEquals(52, solitaire.stock.size + solitaire.tableau.sumOf { it.size })
    }
}
