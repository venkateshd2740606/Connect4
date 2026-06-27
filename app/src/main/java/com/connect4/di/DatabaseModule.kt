package com.connect4.di

import android.content.Context
import androidx.room.Room
import com.connect4.data.local.database.Connect4Database
import com.connect4.data.local.database.dao.AchievementDao
import com.connect4.data.local.database.dao.ChallengeDao
import com.connect4.data.local.database.dao.EconomyDao
import com.connect4.data.local.database.dao.GameDao
import com.connect4.data.local.database.dao.ProfileDao
import com.connect4.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): Connect4Database =
        Room.databaseBuilder(context, Connect4Database::class.java, "connect4.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: Connect4Database): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: Connect4Database): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: Connect4Database): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: Connect4Database): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: Connect4Database): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: Connect4Database): ProfileDao = db.profileDao()
}
