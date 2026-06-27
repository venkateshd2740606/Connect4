package com.connect4.data

import com.connect4.domain.model.Difficulty
import com.connect4.domain.model.GameStatus
import com.connect4.engine.Connect4Engine
import com.connect4.engine.Connect4Generator
import com.connect4.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = Connect4Generator.generate(1L, 1, Difficulty.EASY)
        val game = Connect4Engine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = Connect4Generator.generate(1L, 1, Difficulty.EASY)
        val withHints = Connect4Engine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = Connect4Engine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
