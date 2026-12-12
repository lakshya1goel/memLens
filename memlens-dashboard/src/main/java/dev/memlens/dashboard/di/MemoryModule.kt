package dev.memlens.dashboard.di

import android.content.Context
import dev.memlens.core.MemoryConfig

import dev.memlens.domain.MemoryRepository
import dev.memlens.domain.ObserveMemorySnapshotsUseCase
import dev.memlens.monitor.AndroidMemoryMonitor
import dev.memlens.monitor.AndroidMemoryRepository
import dev.memlens.recorder.MemorySnapshotRecorder
import dev.memlens.storage.FileSessionStore
import dev.memlens.storage.SessionStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MemoryModule {

    @Provides
    @Singleton
    fun provideMemoryConfig(): MemoryConfig {
        return MemoryConfig(
            samplingIntervalMillis = 1_000L,
            maxSnapshots = 120
        )
    }

    @Provides
    @Singleton
    fun provideAndroidMemoryMonitor(): AndroidMemoryMonitor {
        return AndroidMemoryMonitor()
    }

    @Provides
    @Singleton
    fun provideMemorySnapshotRecorder(
        config: MemoryConfig
    ): MemorySnapshotRecorder {
        return MemorySnapshotRecorder(config)
    }

    @Provides
    @Singleton
    fun provideMemoryRepository(
        monitor: AndroidMemoryMonitor,
        recorder: MemorySnapshotRecorder,
        config: MemoryConfig
    ): MemoryRepository {
        return AndroidMemoryRepository(
            monitor = monitor,
            recorder = recorder,
            config = config
        )
    }

    @Provides
    fun provideObserveMemorySnapshotsUseCase(
        repository: MemoryRepository
    ): ObserveMemorySnapshotsUseCase {
        return ObserveMemorySnapshotsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSessionStore(
        @ApplicationContext context: Context
    ): SessionStore {
        return FileSessionStore(File(context.filesDir, "memlens-sessions"))
    }
}