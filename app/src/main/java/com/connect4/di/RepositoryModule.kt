package com.connect4.di

import com.connect4.data.repository.ChallengeRepositoryImpl
import com.connect4.data.repository.GameRepositoryImpl
import com.connect4.data.repository.PreferencesRepositoryImpl
import com.connect4.data.repository.ProgressionRepositoryImpl
import com.connect4.domain.repository.ChallengeRepository
import com.connect4.domain.repository.GameRepository
import com.connect4.domain.repository.PreferencesRepository
import com.connect4.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
