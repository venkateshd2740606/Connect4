package com.connect4.multiplayer

import com.connect4.domain.model.Connect4Game
import com.connect4.domain.model.Connect4LevelMode
import com.connect4.domain.model.Connect4Player
import com.connect4.domain.model.Difficulty
import com.connect4.domain.model.MultiplayerMode
import com.connect4.domain.model.MultiplayerSession
import com.connect4.engine.Connect4Engine
import com.connect4.engine.Connect4Generator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: Connect4Game? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = Connect4Generator.generate(seed, 1, difficulty).copy(mode = Connect4LevelMode.VS_AI)
        val game = Connect4Engine.createInitialGame(level)
        playerGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): Connect4Game? = playerGame

    fun applyPlayerDrop(col: Int): Connect4Game? {
        val game = playerGame ?: return null
        if (game.currentPlayer != Connect4Player.RED) return null
        val updated = Connect4Engine.dropDisc(game, col) ?: return null
        playerGame = updated
        return updated
    }

    fun applyBotMove(): Connect4Game? {
        val game = playerGame ?: return null
        if (game.currentPlayer != Connect4Player.YELLOW || game.isCompleted) return game
        val col = Connect4Engine.getBestMove(game) ?: return game
        val updated = Connect4Engine.dropDisc(game, col) ?: return game
        playerGame = updated
        val session = _session.value
        if (session != null && updated.winner == Connect4Player.YELLOW) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + 1,
                activePlayerName = playerName
            )
        }
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = Connect4Generator.generate(
            newSeed,
            session.localScore + session.remoteScore + 1,
            session.difficulty
        ).copy(mode = Connect4LevelMode.VS_AI)
        playerGame = Connect4Engine.createInitialGame(level)
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
    }
}
