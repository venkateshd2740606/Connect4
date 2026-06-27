package com.connect4.domain.repository

import com.connect4.domain.model.Achievement
import com.connect4.domain.model.ChallengeRecord
import com.connect4.domain.model.ChallengeType
import com.connect4.domain.model.Connect4Game
import com.connect4.domain.model.Connect4Level
import com.connect4.domain.model.Difficulty
import com.connect4.domain.model.EconomyState
import com.connect4.domain.model.PuzzleProfile
import com.connect4.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): Connect4Game
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): Connect4Game
    suspend fun createTutorialGame(tutorialIndex: Int): Connect4Game?
    suspend fun createEndlessGame(wave: Int): Connect4Game
    suspend fun saveGame(game: Connect4Game): Long
    suspend fun getGame(gameId: Long): Connect4Game?
    suspend fun getInProgressGame(): Connect4Game?
    fun observeInProgressGame(): Flow<Connect4Game?>
    suspend fun completeGame(game: Connect4Game): Connect4Game
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): Connect4Level
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): Connect4Game
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: Connect4Game)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: Connect4Game,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.connect4.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.connect4.domain.model.UserPreferences) -> com.connect4.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
