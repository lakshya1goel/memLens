package dev.memlens.monitor

import dev.memlens.core.MemoryConfig
import dev.memlens.core.MemorySnapshot
import dev.memlens.domain.MemoryRepository
import dev.memlens.recorder.MemorySnapshotRecorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AndroidMemoryRepository(
    private val monitor: AndroidMemoryMonitor,
    private val recorder: MemorySnapshotRecorder,
    private val config: MemoryConfig
) : MemoryRepository {

    override fun observeSnapshots(): Flow<MemorySnapshot> = flow {
        while (true) {
            val snapshot = monitor.captureSnapshot()

            recorder.record(snapshot)
            emit(snapshot)

            delay(config.samplingIntervalMillis)
        }
    }
}