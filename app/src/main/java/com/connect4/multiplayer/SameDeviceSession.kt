package com.connect4.multiplayer

import com.connect4.domain.model.Connect4Player
import com.connect4.domain.model.Difficulty
import com.connect4.domain.model.MultiplayerMode
import com.connect4.domain.model.MultiplayerSession
import com.connect4.domain.model.Connect4Game
import com.connect4.engine.Connect4Engine
import com.connect4.engine.Connect4Generator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SameDeviceSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var sharedGame: Connect4Game? = null
    private var activePlayer = Connect4Player.RED
    private var playerOneName = "Player 1"
    private var playerTwoName = "Player 2"

    fun start(playerOne: String, playerTwo: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerOneName = playerOne
        playerTwoName = playerTwo
        val level = Connect4Generator.generate(seed, 1, difficulty)
        val game = Connect4Engine.createInitialGame(level)
        sharedGame = game
        activePlayer = Connect4Player.RED
        publishSession(difficulty, seed, isActive = true)
    }

    fun getActiveGame(): Connect4Game? = sharedGame

    fun applyDrop(col: Int): Connect4Game? {
        val game = sharedGame ?: return null
        if (game.currentPlayer != activePlayer) return null
        val updated = Connect4Engine.dropDisc(game, col) ?: return null

        if (updated.isCompleted) {
            val session = _session.value ?: return updated
            val roundWinnerIsPlayerOne = updated.winner == Connect4Player.RED
            val newLocalScore = session.localScore + if (roundWinnerIsPlayerOne) 1 else 0
            val newRemoteScore = session.remoteScore + if (roundWinnerIsPlayerOne) 0 else 1
            val newLevel = Connect4Generator.generate(
                session.seed + newLocalScore + newRemoteScore,
                newLocalScore + newRemoteScore + 1,
                session.difficulty
            )
            val newGame = Connect4Engine.createInitialGame(newLevel)
            sharedGame = newGame
            activePlayer = Connect4Player.RED
            _session.value = session.copy(
                localScore = newLocalScore,
                remoteScore = newRemoteScore,
                activePlayerName = playerOneName
            )
            return updated
        }

        sharedGame = updated
        activePlayer = updated.currentPlayer
        publishSession(
            difficulty = _session.value?.difficulty ?: Difficulty.MEDIUM,
            seed = _session.value?.seed ?: System.currentTimeMillis(),
            isActive = true
        )
        return updated
    }

    fun end() {
        _session.value = null
        sharedGame = null
        activePlayer = Connect4Player.RED
    }

    private fun publishSession(difficulty: Difficulty, seed: Long, isActive: Boolean) {
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerOneName,
            remotePlayerName = playerTwoName,
            activePlayerName = if (activePlayer == Connect4Player.RED) playerOneName else playerTwoName,
            localScore = _session.value?.localScore ?: 0,
            remoteScore = _session.value?.remoteScore ?: 0,
            isActive = isActive,
            seed = seed,
            difficulty = difficulty
        )
    }
}
