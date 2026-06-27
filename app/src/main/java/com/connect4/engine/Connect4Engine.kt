package com.connect4.engine

import androidx.compose.ui.graphics.Color
import com.connect4.domain.model.Connect4Game
import com.connect4.domain.model.Connect4Level
import com.connect4.domain.model.Connect4LevelMode
import com.connect4.domain.model.Connect4Player
import com.connect4.domain.model.GameStatus

object Connect4Palette {
    val red = Color(0xFFE53935)
    val yellow = Color(0xFFFDD835)
    val boardBackground = Color(0xFF1565C0)
    val emptySlot = Color(0xFF0D47A1)

    fun colorForDisc(value: Int): Color = when (value) {
        Connect4Engine.RED -> red
        Connect4Engine.YELLOW -> yellow
        else -> emptySlot
    }
}

object Connect4Engine {

    const val ROWS = 6
    const val COLS = 7
    const val EMPTY = 0
    const val RED = 1
    const val YELLOW = 2
    const val WIN_LENGTH = 4
    private const val AI_DEPTH = 4

    fun emptyBoard(): List<List<Int>> = List(ROWS) { List(COLS) { EMPTY } }

    fun createInitialGame(level: Connect4Level): Connect4Game {
        val board = if (level.initialBoard.isEmpty()) emptyBoard() else level.initialBoard
        return Connect4Game(
            level = level,
            board = board.map { it.toList() },
            currentPlayer = Connect4Player.RED
        )
    }

    fun canDrop(game: Connect4Game, col: Int): Boolean {
        if (col !in 0 until COLS) return false
        if (game.isCompleted || game.isDraw) return false
        return game.board[0][col] == EMPTY
    }

    fun dropDisc(game: Connect4Game, col: Int): Connect4Game? {
        if (!canDrop(game, col)) return null

        val board = game.board.map { it.toMutableList() }.toMutableList()
        var row = ROWS - 1
        while (row >= 0 && board[row][col] != EMPTY) row--
        if (row < 0) return null

        val disc = game.currentPlayer.discValue
        board[row][col] = disc

        val winLine = findWinningLine(board, disc)
        val winner = winLine?.let { playerFromDisc(disc) }
        val draw = winner == null && board.all { r -> r.all { it != EMPTY } }
        val gameOver = winner != null || draw

        return game.copy(
            board = board.map { it.toList() },
            moves = game.moves + 1,
            winner = winner,
            winningCells = winLine ?: emptyList(),
            isDraw = draw,
            currentPlayer = if (gameOver) game.currentPlayer else game.currentPlayer.opponent(),
            status = if (gameOver) GameStatus.COMPLETED else game.status,
            completedAt = if (gameOver) System.currentTimeMillis() else game.completedAt,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun findWinningLine(board: List<List<Int>>, disc: Int): List<Pair<Int, Int>>? {
        val directions = listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)
        for (row in 0 until ROWS) {
            for (col in 0 until COLS) {
                if (board[row][col] != disc) continue
                for ((dr, dc) in directions) {
                    val cells = (0 until WIN_LENGTH).map { step ->
                        row + dr * step to col + dc * step
                    }
                    if (cells.all { (r, c) ->
                            r in 0 until ROWS && c in 0 until COLS && board[r][c] == disc
                        }
                    ) {
                        return cells
                    }
                }
            }
        }
        return null
    }

    fun isDraw(game: Connect4Game): Boolean =
        game.board.all { row -> row.all { it != EMPTY } } && game.winner == null

    fun isWon(game: Connect4Game): Boolean = game.winner != null

    fun getValidColumns(game: Connect4Game): List<Int> =
        (0 until COLS).filter { canDrop(game, it) }

    fun getBestMove(game: Connect4Game, depth: Int = AI_DEPTH, aiPlayer: Connect4Player = Connect4Player.YELLOW): Int? {
        val columns = getValidColumns(game)
        if (columns.isEmpty()) return null

        var bestScore = Int.MIN_VALUE
        var bestCol = columns.first()
        for (col in columns) {
            val next = dropDisc(game, col) ?: continue
            val score = minimax(next, depth - 1, false, aiPlayer)
            if (score > bestScore) {
                bestScore = score
                bestCol = col
            }
        }
        return bestCol
    }

    private fun minimax(
        game: Connect4Game,
        depth: Int,
        maximizing: Boolean,
        aiPlayer: Connect4Player
    ): Int {
        val humanPlayer = aiPlayer.opponent()
        when (game.winner) {
            aiPlayer -> return 1000 + depth
            humanPlayer -> return -1000 - depth
            else -> Unit
        }
        if (game.isDraw || depth == 0) return evaluateBoard(game.board, aiPlayer)

        val columns = getValidColumns(game)
        if (columns.isEmpty()) return 0

        return if (maximizing) {
            columns.maxOf { col ->
                minimax(dropDisc(game, col) ?: return 0, depth - 1, false, aiPlayer)
            }
        } else {
            columns.minOf { col ->
                minimax(dropDisc(game, col) ?: return 0, depth - 1, true, aiPlayer)
            }
        }
    }

    private fun evaluateBoard(board: List<List<Int>>, aiPlayer: Connect4Player): Int {
        val human = aiPlayer.opponent()
        var score = 0
        val centerCol = COLS / 2
        for (row in 0 until ROWS) {
            if (board[row][centerCol] == aiPlayer.discValue) score += 3
            if (board[row][centerCol] == human.discValue) score -= 3
        }
        score += countWindows(board, aiPlayer.discValue) * 2
        score -= countWindows(board, human.discValue) * 2
        return score
    }

    private fun countWindows(board: List<List<Int>>, disc: Int): Int {
        var count = 0
        val opponent = if (disc == RED) YELLOW else RED
        val directions = listOf(
            { r: Int, c: Int -> (0 until WIN_LENGTH).map { board[r][c + it] } },
            { r: Int, c: Int -> (0 until WIN_LENGTH).map { board[r + it][c] } },
            { r: Int, c: Int -> (0 until WIN_LENGTH).map { board[r + it][c + it] } },
            { r: Int, c: Int -> (0 until WIN_LENGTH).map { board[r + it][c - it] } }
        )
        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                for (window in directions) {
                    val cells = runCatching { window(r, c) }.getOrNull() ?: continue
                    if (cells.size != WIN_LENGTH) continue
                    val mine = cells.count { it == disc }
                    val theirs = cells.count { it == opponent }
                    if (mine > 0 && theirs == 0) count++
                }
            }
        }
        return count
    }

    fun getHintMove(game: Connect4Game): Int? {
        for (col in getValidColumns(game)) {
            val next = dropDisc(game, col) ?: continue
            if (next.winner == game.currentPlayer) return col
        }
        for (col in getValidColumns(game)) {
            val next = dropDisc(game, col) ?: continue
            if (next.winner == game.currentPlayer.opponent()) return col
        }
        return getValidColumns(game).firstOrNull()
    }

    fun applyHint(game: Connect4Game): Connect4Game {
        val col = getHintMove(game) ?: return game
        return dropDisc(game, col)?.copy(hintsUsed = game.hintsUsed + 1) ?: game
    }

    fun validateLevel(level: Connect4Level): Boolean {
        return when (level.mode) {
            Connect4LevelMode.VS_AI -> level.initialBoard.isEmpty() || level.initialBoard.size == ROWS
            Connect4LevelMode.PUZZLE -> {
                if (level.initialBoard.size != ROWS) false
                else {
                    val game = createInitialGame(level)
                    getHintMove(game) != null
                }
            }
        }
    }

    fun solve(game: Connect4Game): List<Int>? {
        if (isWon(game)) return emptyList()
        val winningCol = getHintMove(game) ?: return null
        return listOf(winningCol)
    }

    fun optimalMoveCount(game: Connect4Game): Int = solve(createInitialGame(game.level))?.size ?: 1

    private fun playerFromDisc(disc: Int): Connect4Player? = when (disc) {
        RED -> Connect4Player.RED
        YELLOW -> Connect4Player.YELLOW
        else -> null
    }
}
