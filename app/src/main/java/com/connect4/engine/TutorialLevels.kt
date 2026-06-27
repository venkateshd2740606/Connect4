package com.connect4.engine

import com.connect4.domain.model.Connect4Level
import com.connect4.domain.model.Connect4LevelMode
import com.connect4.domain.model.Difficulty

object TutorialLevels {

    val all: List<Connect4Level> = listOf(
        level1WinInOne(),
        level2Block(),
        level3Vertical(),
        level4Diagonal(),
        level5Setup()
    )

    fun getTutorialLevel(index: Int): Connect4Level? = all.getOrNull(index)

    private fun empty(): List<List<Int>> = Connect4Engine.emptyBoard()

    private fun board(vararg rows: String): List<List<Int>> = rows.map { row ->
        row.map { ch ->
            when (ch) {
                'R' -> Connect4Engine.RED
                'Y' -> Connect4Engine.YELLOW
                else -> Connect4Engine.EMPTY
            }
        }
    }

    private fun level1WinInOne(): Connect4Level = Connect4Level(
        seed = 1,
        levelNumber = 1,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        mode = Connect4LevelMode.PUZZLE,
        initialBoard = board(
            ".......",
            ".......",
            ".......",
            ".......",
            "RRR....",
            "YYY...."
        )
    )

    private fun level2Block(): Connect4Level = Connect4Level(
        seed = 2,
        levelNumber = 2,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        mode = Connect4LevelMode.PUZZLE,
        initialBoard = board(
            ".......",
            ".......",
            ".......",
            "RRR....",
            "YYY....",
            "......."
        )
    )

    private fun level3Vertical(): Connect4Level = Connect4Level(
        seed = 3,
        levelNumber = 3,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        mode = Connect4LevelMode.PUZZLE,
        initialBoard = board(
            ".......",
            "R......",
            "R......",
            "R......",
            "Y......",
            "Y......"
        )
    )

    private fun level4Diagonal(): Connect4Level = Connect4Level(
        seed = 4,
        levelNumber = 4,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        mode = Connect4LevelMode.PUZZLE,
        initialBoard = board(
            ".......",
            "......R",
            ".....R.",
            "....R..",
            "...Y...",
            "..Y...."
        )
    )

    private fun level5Setup(): Connect4Level = Connect4Level(
        seed = 5,
        levelNumber = 5,
        difficulty = Difficulty.MEDIUM,
        isTutorial = true,
        mode = Connect4LevelMode.VS_AI,
        initialBoard = empty()
    )
}
