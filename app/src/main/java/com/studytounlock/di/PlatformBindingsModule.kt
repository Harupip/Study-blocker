package com.studytounlock.di

import com.studytounlock.data.repository.UnlockRepository
import com.studytounlock.platform.blocking.UnlockExpiryScheduler
import com.studytounlock.platform.blocking.UnlockExpirySchedulerContract
import com.studytounlock.platform.blocking.BlockLauncher
import com.studytounlock.platform.blocking.ForegroundAppDetector
import com.studytounlock.platform.blocking.LockOverlayLauncher
import com.studytounlock.platform.blocking.UsageStatsForegroundAppDetector
import com.studytounlock.domain.blocking.ActiveUnlockProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PlatformBindingsModule {
    @Binds
    abstract fun bindForegroundAppDetector(
        detector: UsageStatsForegroundAppDetector,
    ): ForegroundAppDetector

    @Binds
    abstract fun bindLockOverlayLauncher(
        launcher: BlockLauncher,
    ): LockOverlayLauncher

    @Binds
    abstract fun bindActiveUnlockProvider(
        repository: UnlockRepository,
    ): ActiveUnlockProvider

    @Binds
    abstract fun bindUnlockExpiryScheduler(
        scheduler: UnlockExpiryScheduler,
    ): UnlockExpirySchedulerContract
}
