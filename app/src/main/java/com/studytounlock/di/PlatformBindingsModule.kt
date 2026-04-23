package com.studytounlock.di

import com.studytounlock.platform.blocking.BlockLauncher
import com.studytounlock.platform.blocking.ForegroundAppDetector
import com.studytounlock.platform.blocking.LockOverlayLauncher
import com.studytounlock.platform.blocking.UsageStatsForegroundAppDetector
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
}
