package com.connect4.engine

import com.connect4.domain.model.Connect4Level
import com.connect4.domain.model.Connect4LevelMode
import com.connect4.domain.model.Connect4Player
import com.connect4.domain.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Connect4EngineTest {

    @Test
    fun horizontalWin_detectsFourInRow() {
        val board = Connect4Engine.emptyBoard().map { it.toMutableList() }.toMutableList()
        for (col in 0 until 4) board[5][col] = Connect4Engine.RED
        val line = Connect4Engine.findWinningLine(board, Connect4Engine.RED)
        assertNotNull(line)
        assertEquals(4, line!!.size)
    }

    @Test
    fun verticalWin_detectsFourInColumn() {
        val board = Connect4Engine.emptyBoard().map { it.toMutableList() }.toMutableList()
        for (row in 2 until 6) board[row][3] = Connect4Engine.YELLOW
        val line = Connect4Engine.findWinningLine(board, Connect4Engine.YELLOW)
        assertNotNull(line)
        assertEquals(4, line!!.size)
    }

    @Test
    fun diagonalWin_detectsFourOnDiagonal() {
        val board = Connect4Engine.emptyBoard().map { it.toMutableList() }.toMutableList()
        for (i in 0 until 4) board[5 - i][i] = Connect4Engine.RED
        val line = Connect4Engine.findWinningLine(board, Connect4Engine.RED)
        assertNotNull(line)
        assertEquals(4, line!!.size)
    }

    @Test
    fun fullColumn_rejectsDrop() {
        val board = Connect4Engine.emptyBoard().map { it.toMutableList() }.toMutableList()
        for (row in 0 until Connect4Engine.ROWS) board[row][0] = Connect4Engine.RED
        val level = Connect4Level(
            seed = 1,
            levelNumber = 1,
            difficulty = Difficulty.EASY,
            initialBoard = board.map { it.toList() },
            mode = Connect4LevelMode.VS_AI
        )
        val game = Connect4Engine.createInitialGame(level)
        assertFalse(Connect4Engine.canDrop(game, 0))
        assertNull(Connect4Engine.dropDisc(game, 0))
    }

    @Test
    fun draw_detectsFullBoardWithoutWinner() {
        val board = listOf(
            listOf(1, 2, 1, 2, 1, 2, 1),
            listOf(2, 1, 2, 1, 2, 1, 2),
            listOf(1, 2, 1, 2, 1, 2, 1),
            listOf(2, 1, 2, 1, 2, 1, 2),
            listOf(2, 1, 2, 1, 2, 1, 2),
            listOf(1, 2, 1, 2, 1, 2, 1)
        )
        val level = Connect4Level(
            seed = 1,
            levelNumber = 1,
            difficulty = Difficulty.EASY,
            initialBoard = board,
            mode = Connect4LevelMode.VS_AI
        )
        val game = Connect4Engine.createInitialGame(level)
        assertTrue(Connect4Engine.isDraw(game))
        assertNull(game.winner)
    }

    @Test
    fun dropDisc_placesDiscWithGravity() {
        val level = Connect4Level(
            seed = 1,
            levelNumber = 1,
            difficulty = Difficulty.EASY,
            mode = Connect4LevelMode.VS_AI
        )
        var game = Connect4Engine.createInitialGame(level)
        game = Connect4Engine.dropDisc(game, 3)!!
        assertEquals(Connect4Engine.RED, game.board[5][3])
        assertEquals(Connect4Player.YELLOW, game.currentPlayer)
    }

    @Test
    fun tutorialLevel_isValid() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(Connect4Engine.validateLevel(level))
    }

    @Test
    fun generatedLevel_isValid() {
        val level = Connect4Generator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(Connect4Engine.validateLevel(level))
    }
}
