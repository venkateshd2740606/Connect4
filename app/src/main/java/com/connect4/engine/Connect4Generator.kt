package com.connect4.engine

import com.connect4.domain.model.Connect4Level
import com.connect4.domain.model.Connect4LevelMode
import com.connect4.domain.model.Connect4Player
import com.connect4.domain.model.Difficulty
import com.connect4.domain.model.GenerationProfile
import kotlin.random.Random

object Connect4Generator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): Connect4Level {
        val mode = if (levelNumber % 2 == 0 || difficulty == Difficulty.BEGINNER) {
            Connect4LevelMode.PUZZLE
        } else {
            Connect4LevelMode.VS_AI
        }
        if (mode == Connect4LevelMode.VS_AI) {
            return Connect4Level(
                seed = seed,
                levelNumber = levelNumber,
                difficulty = difficulty,
                initialBoard = Connect4Engine.emptyBoard(),
                mode = Connect4LevelMode.VS_AI,
                isEndless = difficulty == Difficulty.ENDLESS
            )
        }

        var attemptSeed = seed
        repeat(32) {
            val puzzle = buildPuzzle(attemptSeed, levelNumber, difficulty, generationProfile)
            if (Connect4Engine.validateLevel(puzzle)) return puzzle
            attemptSeed++
        }
        return TutorialLevels.getTutorialLevel(0)!!.copy(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            isTutorial = false,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): Connect4Level = generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Connect Four Level\nSeed: $seed\nLevel: $levelNumber\nDifficulty: ${difficulty.name}"

    private fun buildPuzzle(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        profile: GenerationProfile
    ): Connect4Level {
        val random = Random(seed)
        val board = Connect4Engine.emptyBoard().map { it.toMutableList() }.toMutableList()
        val movesToSetup = puzzleSetupMoves(difficulty) + profile.puzzleDepthModifier.coerceIn(0, 2)
        var current = Connect4Player.RED
        repeat(movesToSetup) {
            val game = Connect4Engine.createInitialGame(
                Connect4Level(
                    seed = seed,
                    levelNumber = levelNumber,
                    difficulty = difficulty,
                    initialBoard = board.map { it.toList() },
                    mode = Connect4LevelMode.PUZZLE
                )
            ).copy(currentPlayer = current)
            val columns = Connect4Engine.getValidColumns(game).shuffled(random)
            val col = columns.firstOrNull() ?: return@repeat
            Connect4Engine.dropDisc(game, col)?.let { next ->
                for (r in 0 until Connect4Engine.ROWS) {
                    for (c in 0 until Connect4Engine.COLS) {
                        board[r][c] = next.board[r][c]
                    }
                }
                current = next.currentPlayer
            }
        }
        return Connect4Level(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            initialBoard = board.map { it.toList() },
            mode = Connect4LevelMode.PUZZLE,
            puzzleDepth = 1,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    private fun puzzleSetupMoves(difficulty: Difficulty): Int = when (difficulty) {
        Difficulty.BEGINNER -> 4
        Difficulty.EASY -> 6
        Difficulty.MEDIUM -> 8
        Difficulty.HARD -> 10
        Difficulty.EXPERT -> 12
        Difficulty.MASTER -> 14
        Difficulty.ENDLESS -> 8
    }
}
